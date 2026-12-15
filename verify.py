"""Run after Maven package. Uses a disposable on-disk H2 database."""
import json, socket, subprocess, tempfile, time
from pathlib import Path
from contextlib import contextmanager
from urllib.request import Request, urlopen
from urllib.error import HTTPError

jar = next(Path("target").glob("DevConnect-*.jar")).resolve()
with socket.socket() as sock:
    sock.bind(("127.0.0.1", 0))
    port = sock.getsockname()[1]
base = f"http://127.0.0.1:{port}/api/v1/"

def call(path, method="GET", body=None, expected=200):
    data = json.dumps(body).encode() if body is not None else None
    req = Request(base + path, data, {"Content-Type": "application/json"}, method=method)
    try:
        response = urlopen(req, timeout=10)
    except HTTPError as exc:
        response = exc
    with response:
        raw = response.read()
        print(method, path, response.status, flush=True)
        assert response.status == expected, raw
        if expected < 400:
            return json.loads(raw)

@contextmanager
def running(folder):
    proc = subprocess.Popen(["java", "-jar", str(jar), f"--server.port={port}",
                             "--server.address=127.0.0.1", "--spring.datasource.url=jdbc:h2:file:./check",
                             "--spring.datasource.username=sa", "--spring.datasource.password="], cwd=folder)
    try:
        for _ in range(90):
            if proc.poll() is not None:
                raise RuntimeError("Server stopped")
            try:
                with urlopen(base + "status", timeout=2):
                    break
            except OSError:
                time.sleep(1)
        else:
            raise TimeoutError("Startup")
        yield
    finally:
        if proc.poll() is None:
            proc.terminate()
            proc.wait(timeout=30)

with tempfile.TemporaryDirectory() as folder:
    with running(folder):
        java = next(s["id"] for s in call("skills") if s["name"] == "Java")
        d = dict(name="Asha", email="asha@example.org", phoneNumber="9000000001",
                 bio="Builder", yearsOfExperience=2, skillIds=[java])
        owner = call("developers", "POST", d, 201)
        uid = owner["id"]
        call("developers", "POST", d, 409)
        member = call("developers", "POST", dict(d, name="Raj", email="raj@example.org",
                                                phoneNumber="9000000002"), 201)["id"]
        p = dict(title="Atlas", description="Maps", status="OPEN", ownerId=uid, memberIds=[member])
        project = call("projects", "POST", p, 201)
        pid = project["id"]
        call("projects", "POST", dict(p, ownerId=9999), 404)
        call("projects", "POST", dict(p, memberIds=[member, member]), 409)
        saved = {}
        for route, first, full, patch, fields in [
            ("developers", owner, dict(d, city="Goa"), dict(bio="Updated", city=None),
             "id name email phoneNumber bio city yearsOfExperience skillIds skills gitHubUrl linkedInUrl createdAt updatedAt"),
            ("projects", project, dict(p, title="Atlas 2"), dict(status="COMPLETED", title=None),
             "id title description status ownerId memberIds createdAt updatedAt")]:
            path = route + "/" + str(first["id"])
            assert set(first) == set(fields.split())
            assert call(path) == first and first in call(route)
            call(route + "/9999", expected=404)
            replaced = call(path, "PUT", full)
            assert all(replaced[k] == v for k, v in full.items())
            changed = call(path, "PATCH", patch)
            assert changed["createdAt"] == first["createdAt"]
            for key, value in replaced.items():
                if key != "updatedAt":
                    assert changed[key] == (patch.get(key) if patch.get(key) is not None else value)
            saved[path] = changed
            hits = call(route + "/search?skill=jAvA")
            assert len(hits) == (2 if route == "developers" else 1)
            assert call(route + "/search?skill=Missing") == []
        for person in (uid, member):
            assert [x["id"] for x in call(f"projects/developer/{person}")] == [pid]
        call("projects/developer/9999", expected=404)
    with running(folder):
        for path, original in saved.items():
            assert call(path) == original
    print("All endpoint and restart checks passed")
