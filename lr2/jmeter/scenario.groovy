import groovy.json.JsonOutput
import groovy.json.JsonSlurper
import java.net.http.*
import java.time.Duration
import java.util.concurrent.*
import org.apache.jmeter.samplers.SampleResult as HttpSample

// Every JMeter worker owns a separate cookie jar and authenticated HTTP session.
def stage = Parameters.trim()
def state = props.get('route.lab.state')
int i = ctx.threadNum
int users = state.users
def tag = state.tag
def prefix = "${tag}_${i}"
def notes = []
def barrier = { state.barrier.await(45, TimeUnit.SECONDS) }
def client = vars.getObject('client')
def call = { String method, String path, Object body, List expected ->
    def request = HttpRequest.newBuilder(URI.create(state.base + '/api/' + path))
        .timeout(Duration.ofSeconds(30)).header('X-Route-Client','1')
        .header('Content-Type','application/json')
        .method(method, body == null ? HttpRequest.BodyPublishers.noBody() :
            HttpRequest.BodyPublishers.ofString(JsonOutput.toJson(body))).build()
    def sample = new HttpSample()
    sample.setSampleLabel(method + ' ' + path.split('\\?')[0])
    sample.sampleStart()
    def response = client.send(request, HttpResponse.BodyHandlers.ofString())
    sample.sampleEnd()
    sample.setResponseCode(response.statusCode().toString())
    sample.setResponseData(response.body(), 'UTF-8')
    sample.setDataType(HttpSample.TEXT)
    sample.setSuccessful(expected.contains(response.statusCode()))
    SampleResult.addSubResult(sample, false)
    notes << [method:method,path:path,status:response.statusCode()]
    assert expected.contains(response.statusCode()): "${method} ${path}: ${response.statusCode()} ${response.body()}"
    def data = response.body() ? new JsonSlurper().parseText(response.body()) : null
    [code:response.statusCode(), data:data]
}
def loc = { String name -> [name:name, x:1, y:2] }
def row = { String name, long n ->
    [name:name,coordinates:[x:state.number+n,y:0],from:loc(name+'_from'),
     to:loc(name+'_to'),distance:10,rating:3]
}
def form = { r -> [name:r.name,coordinatesId:r.coordinates.id,fromId:r.from.id,
                   toId:r.to.id,distance:r.distance,rating:r.rating,version:r.version ?: 0] }
def routes = { String name -> call('GET','routes?size=100&filter='+URLEncoder.encode(name,'UTF-8'),null,[200]).data }
def all = { String kind -> call('GET',kind,null,[200]).data }
def race = { String key, Closure action ->
    barrier()
    def outcome = action()
    state.results.put(key+'_'+i,outcome)
    barrier()
    (0..<users).collect { state.results.get(key+'_'+it) }
}
try {
    switch(stage) {
    case 'login':
        client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10))
            .cookieHandler(new CookieManager(null,CookiePolicy.ACCEPT_ALL)).build()
        vars.putObject('client',client)
        def credentials=[login:prefix,password:'Lab-password-42!']
        call('POST','auth/register',credentials,[201])
        call('POST','auth/login',credentials,[200])
        barrier()
        break
    case 'crud':
        def r=call('POST','routes',row(prefix+'_crud',i*100+1),[201]).data
        assert call('GET','routes/'+r.id,null,[200]).data.name == r.name
        def f=form(r); f.distance=111+i
        def updated=call('PUT','routes/'+r.id,f,[200]).data
        assert updated.distance == 111+i
        assert call('GET','routes/'+r.id,null,[200]).data.distance == 111+i
        call('DELETE','routes/'+r.id,null,[204])
        call('GET','routes/'+r.id,null,[404])
        // Remove only this worker's now unreferenced children.
        call('DELETE','coordinates/'+r.coordinates.id,null,[204])
        call('DELETE','locations/'+r.from.id,null,[204])
        call('DELETE','locations/'+r.to.id,null,[204])
        barrier()
        break
    case 'unique_route':
        def values=race(stage) { call('POST','routes',row(tag+'_same_route',1000+i),[201,409]).code }
        assert values.count(201)==1 && values.count(409)==users-1: values
        assert routes(tag+'_same_route').total==1
        break
    case 'unique_location':
        def values=race(stage) { call('POST','locations',loc(tag+'_same_location'),[201,409]).code }
        assert values.count(201)==1 && values.count(409)==users-1: values
        assert all('locations').count { it.name==tag+'_same_location' }==1
        break
    case 'unique_sum':
        def values=race(stage) { call('POST','coordinates',[x:state.number+2000-i,y:i],[201,409]).code }
        assert values.count(201)==1 && values.count(409)==users-1: values
        assert all('coordinates').count { it.x+it.y==state.number+2000 }==1
        break
    case 'prepare_update':
    case 'prepare_delete':
    case 'prepare_mixed':
        if (i == 0) {
            def offset = 3000 + ['prepare_update', 'prepare_delete', 'prepare_mixed'].indexOf(stage)
            def created = call('POST', 'routes', row(tag + '_' + stage, offset), [201]).data
            // Share only the ID. JsonSlurper's LazyMap belongs to the creating thread.
            state.put(stage, created.id)
        }
        barrier()
        // All users read the same version BEFORE the concurrent writes.
        def r=call('GET','routes/'+state.get(stage),null,[200]).data
        vars.putObject(stage,r)
        barrier()
        break
    case 'update':
        def r=vars.getObject('prepare_update'); def f=form(r); f.distance=200+i
        def values=race(stage) { call('PUT','routes/'+r.id,f,[200,409]).code }
        assert values.count(200)==1 && values.count(409)==users-1: "Lost update: ${values}"
        def winner=values.indexOf(200)
        def finalRow=call('GET','routes/'+r.id,null,[200]).data
        assert finalRow.distance==200+winner
        assert finalRow.version==(r.version ?: 0)+1
        break
    case 'delete':
        def r=vars.getObject('prepare_delete')
        def values=race(stage) { call('DELETE','routes/'+r.id,null,[204,404]).code }
        assert values.count(204)==1 && values.count(404)==users-1: values
        call('GET','routes/'+r.id,null,[404])
        break
    case 'mixed':
        def r=vars.getObject('prepare_mixed'); def f=form(r); f.distance=400
        def values=race(stage) {
            i==0 ? call('PUT','routes/'+r.id,f,[200,404]).code : call('DELETE','routes/'+r.id,null,[204,404]).code
        }
        assert values.drop(1).count(204)==1: values
        assert values.drop(1).count(404)==users-2: values
        call('GET','routes/'+r.id,null,[404])
        break
    case 'import_success':
        def r=row(prefix+'_import_ok',4000+i)
        def result=call('POST','imports/routes',[routes:[r]],[201]).data
        assert result.added==1
        assert routes(r.name).total==1
        assert call('POST','imports/locations',[locations:[loc(prefix+'_import_loc')]],[201]).data.added==1
        assert call('POST','imports/coordinates',[coordinates:[[x:state.number+5000+i,y:0]]],[201]).data.added==1
        def history=call('GET','imports/routes',null,[200]).data
        assert history.find { it.id==result.id }.status=='SUCCESS'
        barrier()
        break
    case 'import_race':
        // First record differs, second route name conflicts. Entire losing files must roll back.
        def first=row(prefix+'_batch_first',6000+i*10)
        def second=row(tag+'_batch_shared',6001+i*10)
        // Nested locations must differ too, to isolate ROUTE-name uniqueness.
        second.from=loc(prefix+'_batch_from'); second.to=loc(prefix+'_batch_to')
        def values=race(stage) { call('POST','imports/routes',[routes:[first,second]],[201,409]).code }
        assert values.count(201)==1 && values.count(409)==users-1: values
        def won=values[i]==201
        assert routes(first.name).total==(won ? 1 : 0)
        assert routes(tag+'_batch_shared').total==1
        def locations=all('locations'); def coordinates=all('coordinates')
        assert locations.count { it.name==first.from.name || it.name==first.to.name || it.name==second.from.name || it.name==second.to.name }==(won ? 4 : 0)
        assert coordinates.count { it.x==first.coordinates.x || it.x==second.coordinates.x }==(won ? 2 : 0)
        def h=call('GET','imports/routes',null,[200]).data
        assert h[0].status==(won ? 'SUCCESS' : 'FAILED')
        if(won) assert h[0].added==2
        else assert !h[0].containsKey('added')
        break
    case 'missing_version':
        def r=call('GET','routes/'+state.get('prepare_update'),null,[200]).data
        def f=form(r); f.remove('version')
        call('PUT','routes/'+r.id,f,[428])
        break
    case 'snapshot':
        // Independent filtered range for every pair: no more than one live route in it.
        // Reader repeatedly verifies items and total during another user's create/delete.
        int pair=(int)(i/2)
        String name=tag+'_snapshot_'+pair
        barrier()
        for(int n=0;n<20;n++) {
            if(i%2==0 && i+1<users) {
                def r=call('POST','routes',row(name,10000+pair*100+n),[201]).data
                call('DELETE','routes/'+r.id,null,[204])
                call('DELETE','coordinates/'+r.coordinates.id,null,[204])
                call('DELETE','locations/'+r.from.id,null,[204])
                call('DELETE','locations/'+r.to.id,null,[204])
            } else {
                def page=routes(name)
                assert page.total==page.items.size(): "Inconsistent page: ${page}"
            }
        }
        barrier()
        break
    default: throw new IllegalArgumentException(stage)
    }
    SampleResult.setSuccessful(true)
    SampleResult.setResponseCode('200')
    SampleResult.setResponseMessage('Assertions passed')
} catch(Throwable e) {
    SampleResult.setSuccessful(false)
    SampleResult.setResponseCode('ASSERTION_FAILED')
    SampleResult.setResponseMessage(e.toString())
    notes << [failure:e.toString()]
    log.error('Route lab stage '+stage+' worker '+i,e)
} finally {
    SampleResult.setResponseData(JsonOutput.prettyPrint(JsonOutput.toJson(notes)),'UTF-8')
    // Machine-readable evidence without cookies or passwords. One line per stage and user.
    synchronized(state) {
        new File(props.getProperty('evidence','evidence.jsonl')).append(JsonOutput.toJson(
            [run:tag,stage:stage,user:i,success:SampleResult.isSuccessful(),requests:notes])+'\n','UTF-8')
    }
}
