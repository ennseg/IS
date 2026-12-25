"""Run only against a fresh, disposable deployment. Leaves demonstration data."""
import concurrent.futures
import http.cookiejar
import json
import sys
import urllib.error
import urllib.request
import uuid

base = sys.argv[1].rstrip("/") + "/api/"
tag = uuid.uuid4().hex[:10]


def client():
    return urllib.request.build_opener(urllib.request.HTTPCookieProcessor(http.cookiejar.CookieJar()))


def call(browser, path, body=None, expected=200):
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(base + path, data, {"Content-Type": "application/json", "X-Route-Client": "1"})
    try:
        response = browser.open(req, timeout=45)
    except urllib.error.HTTPError as error:
        response = error
    with response:
        raw = response.read()
        assert response.status == expected, (path, response.status, raw[:500])
        return json.loads(raw) if raw else None


def account(suffix):
    browser = client()
    credentials = {"login": tag + suffix, "password": uuid.uuid4().hex}
    call(browser, "auth/register", credentials, 201)
    call(browser, "auth/login", credentials)
    return browser


def location(name):
    return {"name": tag + name, "x": 2, "y": 3}


a, b = account("a"), account("b")
call(client(), "imports/routes", expected=401)
call(a, "imports/locations", {"locations": [location("A"), location("B")]}, 201)
call(a, "imports/coordinates", {"coordinates": [{"x": 11, "y": 22}]}, 201)
call(a, "imports/coordinates", {"coordinates": [{"x": 18, "y": 15}]}, 409)
row = {"name": tag, "from": location("C"), "to": location("D"),
       "coordinates": {"x": 80, "y": 3}, "distance": 10, "rating": 2}
call(a, "imports/routes", {"routes": [row]}, 201)
before = [call(a, path) for path in ("routes", "locations", "coordinates")]
first = dict(row, name=tag+"2", coordinates={"x": 61, "y": 3},
             **{"from": location("E"), "to": location("F")})
call(a, "imports/routes", {"routes": [first, row]}, 409)
after = [call(a, path) for path in ("routes", "locations", "coordinates")]
assert before == after, "Partial write after rollback"
history = call(a, "imports/routes")
assert history[0]["status"] == "FAILED" and "added" not in history[0]
assert history[1]["added"] == 1
assert call(b, "imports/routes") == []
def race(browser):
    try:
        call(browser, "locations", location("race"), 201)
        return 201
    except AssertionError as exc:
        assert exc.args[0][1] == 409, exc
        return 409
with concurrent.futures.ThreadPoolExecutor(2) as pool:
    assert sorted(pool.map(race, [a, b])) == [201, 409]
print("OK: imports, rollback, history isolation and concurrent uniqueness")
