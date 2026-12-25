"""JMeter may return process exit code 0 even when assertions fail."""
import csv, json, sys
with open(sys.argv[1], encoding='utf-8-sig', newline='') as f:
    samples=list(csv.DictReader(f))
with open(sys.argv[2], encoding='utf-8') as f:
    evidence=[json.loads(line) for line in f]
users=int(sys.argv[3])
failed=[r for r in samples if r['success']!='true']
stages=[r for r in samples if not r['label'].startswith(('GET ','POST ','PUT ','DELETE '))]
assert len(stages)==1+15*users, f'Incomplete JTL: {len(stages)} stages'
assert len(evidence)==15*users, f'Incomplete evidence: {len(evidence)}'
assert not failed and all(r['success'] for r in evidence), f'{len(failed)} failed samples'
print(f'PASS: {len(stages)} stages, {len(samples)} JTL rows, {users} users; all assertions passed')
