import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import java.util.concurrent.CyclicBarrier
import java.util.concurrent.TimeUnit

def baseUrl = props.getProperty('baseUrl', 'http://localhost:8080/lr1').replaceAll('/+$', '')
def file = new File(ctx.threadNum == 0 ? 'import-a.json' : 'import-b.json')
def rows = new JsonSlurper().parse(file).coordinates
def firstSum = rows[0].x + rows[0].y
def sharedSum = rows[1].x + rows[1].y
def cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL)
def client = HttpClient.newBuilder().cookieHandler(cookies).connectTimeout(Duration.ofSeconds(8)).build()

def send = { String method, String path, HttpRequest.BodyPublisher body ->
    def request = HttpRequest.newBuilder(URI.create(baseUrl + '/api/' + path))
        .header('Content-Type', 'application/json')
        .header('X-Route-Client', '1')
        .timeout(Duration.ofSeconds(25))
        .method(method, body)
        .build()
    client.send(request, HttpResponse.BodyHandlers.ofString())
}

def readCoordinates = {
    def response = send('GET', 'coordinates', HttpRequest.BodyPublishers.noBody())
    assert response.statusCode() == 200 : response.body()
    new JsonSlurper().parseText(response.body())
}

try {
    def credentials = [login: 'sum_' + UUID.randomUUID().toString().take(16),
                       password: UUID.randomUUID().toString()]
    def body = HttpRequest.BodyPublishers.ofString(JsonOutput.toJson(credentials))
    def registration = send('POST', 'auth/register', body)
    assert registration.statusCode() == 201 : registration.body()
    def login = send('POST', 'auth/login', body)
    assert login.statusCode() == 200 : login.body()

    def before = readCoordinates()
    assert !before.any { it.x + it.y in [6006, 6007, 6010] } :
        'Use a test database where sums 6006, 6007 and 6010 are free'

    // The same barrier is shared by both JMeter threads.
    CyclicBarrier barrier = props.computeIfAbsent('route.sum.demo.barrier') { new CyclicBarrier(2) }
    barrier.await(30, TimeUnit.SECONDS)
    def result = send('POST', 'imports/coordinates', HttpRequest.BodyPublishers.ofFile(file.toPath()))
    int code = result.statusCode()
    log.info("${file.name}: HTTP ${code} ${result.body()}".toString())
    barrier.await(35, TimeUnit.SECONDS)

    assert code in [201, 409] : result.body()
    def after = readCoordinates()
    def shared = after.findAll { it.x + it.y == sharedSum }
    assert shared.size() == 1 : "Expected exactly one coordinate pair with sum ${sharedSum}"

    boolean won = code == 201
    boolean ownPairSaved = shared[0].x == rows[1].x && shared[0].y == rows[1].y
    assert ownPairSaved == won
    int firstSaved = after.count { it.x + it.y == firstSum }
    assert firstSaved == (won ? 1 : 0) : "First row did not match the outcome of the import"

    def message = "${file.name}: HTTP ${code}; sum ${sharedSum} occurs once; first row saved=${firstSaved}"
    SampleResult.setResponseCode(code.toString())
    SampleResult.setResponseMessage(message.toString())
    SampleResult.setResponseData(result.body(), 'UTF-8')
    SampleResult.setSuccessful(true)
    log.info(message.toString())
} catch (Exception | AssertionError e) {
    SampleResult.setSuccessful(false)
    SampleResult.setResponseCode('FAILED')
    SampleResult.setResponseMessage(e.toString())
    log.error(file.name + ': verification failed', e)
}
