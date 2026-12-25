import java.sql.*
import groovy.json.JsonOutput

// Supplemental deterministic database experiment; does not replace the HTTP test.
def driver = new org.postgresql.Driver()
def credentials = new Properties()
credentials.setProperty('user', props.getProperty('dbUser','postgres'))
credentials.setProperty('password', props.getProperty('dbPassword',''))
def url = props.getProperty('dbUrl','jdbc:postgresql://localhost:5432/routes')
def table = 'jmeter_probe_' + UUID.randomUUID().toString().replace('-','')
def a = driver.connect(url, credentials)
def b = driver.connect(url, credentials)
def result = []
try {
    a.createStatement().withCloseable { it.executeUpdate('CREATE TABLE '+table+' (id INTEGER PRIMARY KEY)') }
    def count = { c -> c.createStatement().withCloseable { s ->
        s.executeQuery('SELECT COUNT(*) FROM '+table).withCloseable { r -> r.next(); r.getInt(1) }
    } }
    [[Connection.TRANSACTION_READ_COMMITTED,'READ COMMITTED',1],
     [Connection.TRANSACTION_REPEATABLE_READ,'REPEATABLE READ',0]].each { level ->
        a.autoCommit=true
        a.createStatement().withCloseable { it.executeUpdate('DELETE FROM '+table) }
        a.transactionIsolation=level[0]; a.autoCommit=false
        b.autoCommit=false
        int before=count(a)
        b.createStatement().withCloseable { it.executeUpdate('INSERT INTO '+table+' VALUES (1)') }
        int uncommitted=count(a)
        b.commit()
        int after=count(a)
        a.commit()
        assert before==0 && uncommitted==0 && after==level[2]
        result << [isolation:level[1],before:before,whileUncommitted:uncommitted,afterCommit:after]
    }
    SampleResult.setSuccessful(true)
    SampleResult.setResponseCode('200')
    SampleResult.setResponseData(JsonOutput.prettyPrint(JsonOutput.toJson(result)),'UTF-8')
    new File(props.getProperty('isolationEvidence','isolation-results.json')).text=JsonOutput.prettyPrint(JsonOutput.toJson(result))
} finally {
    a.rollback(); b.rollback(); a.autoCommit=true
    a.createStatement().withCloseable { it.executeUpdate('DROP TABLE IF EXISTS '+table) }
    a.close(); b.close()
}
