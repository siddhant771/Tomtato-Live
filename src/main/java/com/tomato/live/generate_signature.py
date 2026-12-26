import time
import hmac
import hashlib

secret = b"whsec_aiopen_r2_test"

body = '{"id":"evt_test_001","type":"payment.succeeded","data":{"order_id":1,"amount":250.5}}'

timestamp = str(int(time.time()))

signature = hmac.new(
    secret,
    (timestamp + "." + body).encode("utf-8"),
    hashlib.sha256
).hexdigest()

print("BODY:")
print(body)

print("\nSIGNATURE:")
print(f"t={timestamp},v1={signature}")