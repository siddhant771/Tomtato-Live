
import time
import hmac
import hashlib

secret = b"whsec_aiopen_r2_test"

body = (
    '{"id":"evt_test_001",'
    '"type":"payment.succeeded",'
    '"data":{"order_id":1,"amount":499.00}}'
)

timestamp = str(int(time.time()))

payload = timestamp + "." + body

signature = hmac.new(
    secret,
    payload.encode(),
    hashlib.sha256
).hexdigest()

print("Body:")
print(body)

print("\nX-Signature:")
print(f"t={timestamp},v1={signature}")
