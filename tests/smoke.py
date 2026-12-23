"""Test de bout en bout. Application sur localhost:8080, mot de passe admin Test123!, base jetable."""
import base64, json, struct, urllib.request, zlib, uuid

B = "http://localhost:8080"
AUTH = "Basic " + base64.b64encode(b"admin:Test123!").decode()
ok = fail = 0

def call(method, path, body=None, admin=False, raw=None, headers=None):
    h = dict(headers or {})
    if admin:
        h.update({"Authorization": AUTH, "X-Requested-With": "test"})
    data = raw
    if body is not None:
        data, h["Content-Type"] = json.dumps(body).encode(), "application/json"
    try:
        with urllib.request.urlopen(urllib.request.Request(B + path, data, h, method=method)) as r:
            text = r.read(); return r.status, json.loads(text) if "json" in r.headers.get("Content-Type", "") else text
    except urllib.error.HTTPError as e:
        text = e.read(); return e.code, json.loads(text) if text[:1] == b"{" else text

def check(name, cond):
    global ok, fail
    ok, fail = ok + bool(cond), fail + (not cond)
    print("OK  " if cond else "ECHEC", name)

product = {"name": "Test", "category": "Robes", "price": 1000, "tag": "Nouveau", "sizes": ["M"], "stock": {"M": 5},
           "description": "", "imageUrl": "", "availableForSale": True}
s, p = call("POST", "/api/admin/products", product, admin=True); check("création produit", s == 201)
def order(q, lines=1):
    return call("POST", "/api/orders", {"customerName": "Test", "phone": "0700000000", "deliveryCity": "Abidjan",
        "paymentMethod": "CASH_ON_DELIVERY", "items": [{"productId": p["id"], "size": "M", "quantity": q}] * lines})
def status(i, value):
    return call("PUT", f"/api/admin/orders/{i}/status", {"status": value}, admin=True)[0]
def stock():
    return call("GET", "/api/products/" + p["id"])[1]["stock"]["M"]

check("limite 10 en lignes répétées", order(6, 2)[0] == 400)
check("stock insuffisant refusé", order(6)[0] == 400)
(_, a), (_, b) = order(3), order(3)
check("liste des commandes", any(o["id"] == a["id"] for o in call("GET", "/api/admin/orders", admin=True)[1]))
check("confirmation", status(a["id"], "CONFIRMED") == 200 and stock() == 2)
check("double confirmation refusée", status(a["id"], "CONFIRMED") == 409 and stock() == 2)
check("survente refusée", status(b["id"], "CONFIRMED") == 409 and stock() == 2)
check("annulation rend le stock", status(a["id"], "CANCELLED") == 200 and stock() == 5)
check("commandes sans identifiants", call("GET", "/api/admin/orders")[0] == 401)
check("écriture admin sans en-tête", call("POST", "/api/admin/products", product, headers={"Authorization": AUTH})[0] == 403)
check("JSON illisible", call("POST", "/api/orders", raw=b'{"x', headers={"Content-Type": "application/json"})[1].get("code") == "VALIDATION_ERROR")

def upload(content):
    m = uuid.uuid4().hex
    body = (f'--{m}\r\nContent-Disposition: form-data; name="file"; filename="a.png"\r\nContent-Type: image/png\r\n\r\n').encode() + content + f"\r\n--{m}--\r\n".encode()
    return call("POST", "/api/admin/images", raw=body, admin=True, headers={"Content-Type": "multipart/form-data; boundary=" + m})
def chunk(t, d):
    return struct.pack(">I", len(d)) + t + d + struct.pack(">I", zlib.crc32(t + d))
png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", 1, 1, 8, 2, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(b"\0\xff\0\0")) + chunk(b"IEND", b"")
s, u = upload(png); check("envoi d'image", s == 201 and call("GET", u["url"])[0] == 200)
check("faux fichier image refusé", upload(b"<script>")[0] == 400)
check("page confidentialité", call("GET", "/confidentialite.html")[0] == 200)
codes = [order(1)[0] for _ in range(12)]; check("limite de commandes", codes[-1] == 429)
bad = {"Authorization": "Basic " + base64.b64encode(b"admin:x").decode()}
codes = [call("GET", "/api/admin/orders", headers=bad)[0] for _ in range(12)]; check("blocage force brute", codes[-1] == 429)
print(f"{ok} réussis, {fail} échecs")
