"""Crea hash PBKDF2 para credenciales LOYALTY_AUTH_* sin exponer el secreto en el historial."""
import base64
import getpass
import hashlib
import secrets

secreto = getpass.getpass('PIN o clave (solo para configurar la demo local): ')
if not secreto:
    raise SystemExit('No se puede usar una clave vacía.')
sal = secrets.token_bytes(16)
iteraciones = 250_000
resumen = hashlib.pbkdf2_hmac('sha256', secreto.encode('utf-8'), sal, iteraciones, dklen=32)
url = lambda b: base64.urlsafe_b64encode(b).decode('ascii').rstrip('=')
print(f'pbkdf2${iteraciones}${url(sal)}${url(resumen)}')
