import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.TimeUnit

if (Parameters == 'setup') {
    def file = new File(props.getProperty('demoDir', '.'), 'users.csv')
    int offset = props.getProperty('offset', '0').toInteger()
    def users = file.readLines('UTF-8').drop(1).findAll { it.trim() }.collect { line ->
        def (login, firstX, firstY, sharedX, sharedY) = line.split(',')
        [login: login, first: [x: firstX.toInteger() + offset, y: firstY.toInteger()],
                       shared: [x: sharedX.toInteger() + offset, y: sharedY.toInteger()]]
    }
    assert users.size() == 5 && users*.login.toSet().size() == 5 : 'Need five distinct logins'
    def sum = { it.x + it.y }
    def common = users.collect { sum(it.shared) }.toSet()
    def first = users.collect { sum(it.first) }.toSet()
    assert common.size() == 1 && users*.shared.toSet().size() == 5
    assert first.size() == 5 && first.intersect(common).isEmpty()
    props.put('route.five.demo', [users: users, sums: first + common,
        barrier: new CyclicBarrier(5), codes: new ConcurrentHashMap<Integer, Integer>()])
    return
}

def run = props.get('route.five.demo')
int index = ctx.threadNum
def user = run.users[index]
def base = props.getProperty('baseUrl', 'http://localhost:8080/lr1').replaceAll('/+$', '')
def json = new JsonSlurper()
def cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL)
def client = HttpClient.newBuilder().cookieHandler(cookies).connectTimeout(Duration.ofSeconds(8)).build()
def call = { String method, String path, Map payload, List expected ->
    def body = payload == null ? HttpRequest.BodyPublishers.noBody() :
            HttpRequest.BodyPublishers.ofString(JsonOutput.toJson(payload))
    def request = HttpRequest.newBuilder(URI.create(base + '/api/' + path))
        .timeout(Duration.ofSeconds(30)).header('Content-Type', 'application/json')
        .header('X-Route-Client', '1').method(method, body).build()
    def response = client.send(request, HttpResponse.BodyHandlers.ofString())
    assert response.statusCode() in expected : "${method} ${path}: HTTP ${response.statusCode()} ${response.body()}"
    response
}
def coordinates = { json.parseText(call('GET', 'coordinates', null, [200]).body()) }
def sum = { it.x + it.y }
def credentials = [login: user.login, password: props.getProperty('demoPassword', 'JMeter-demo-2026!')]
call('POST', 'auth/register', credentials, [201, 409])
call('POST', 'auth/login', credentials, [200])

assert !coordinates().any { sum(it) in run.sums } :
    'Some sums already exist. Use an unused -Joffset value or a fresh test database.'
def payload = [coordinates: [user.first, user.shared]]

run.barrier.await(45, TimeUnit.SECONDS)
def response = call('POST', 'imports/coordinates', payload, [201, 409])
int status = response.statusCode()
run.codes.put(index, status)
run.barrier.await(45, TimeUnit.SECONDS)

def codes = run.codes.values()
assert codes.count(201) == 1 && codes.count(409) == 4 : run.codes
boolean won = status == 201
def after = coordinates()
def common = after.findAll { sum(it) == sum(user.shared) }
assert common.size() == 1
assert (common[0].x == user.shared.x && common[0].y == user.shared.y) == won
boolean firstSaved = after.any { it.x == user.first.x && it.y == user.first.y }
assert firstSaved == won : 'First row of the rejected import was not rolled back'
if (won) assert json.parseText(response.body()).added == 2

def evidence = [login: user.login, submitted: payload, importHttp: status,
                sharedSum: sum(user.shared), rowsWithSharedSum: common.size(), firstSaved: firstSaved,
                importResponse: response.body()]
SampleResult.setSampleLabel(user.login + ' import')
SampleResult.setResponseCode(status.toString())
SampleResult.setResponseMessage("${user.login} HTTP ${status}, firstSaved=${firstSaved}")
SampleResult.setResponseData(JsonOutput.prettyPrint(JsonOutput.toJson(evidence)), 'UTF-8')
SampleResult.setSuccessful(true)
log.info('IMPORT_DEMO ' + JsonOutput.toJson(evidence))
