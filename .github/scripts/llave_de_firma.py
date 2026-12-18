"""Crea la llave de firma del APK a partir de la frase guardada en el secreto FIRMA_FRASE.

La misma frase produce siempre el mismo certificado, así que cada versión se instala encima de la
anterior sin desinstalar. La llave nunca se guarda en el repo: se arma en cada compilación, dentro
del runner, y se borra al terminar.

Uso: FIRMA_FRASE=... python3 llave_de_firma.py <salida.p12>
"""

import datetime
import hashlib
import os
import sys

from cryptography import x509
from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import ec
from cryptography.hazmat.primitives.serialization import pkcs12
from cryptography.x509.oid import NameOID

# Orden de la curva P-256: la llave privada debe quedar entre 1 y ORDEN - 1.
ORDEN_P256 = 0xFFFFFFFF00000000FFFFFFFFFFFFFFFFBCE6FAADA7179E84F3B9CAC2FC632551
SAL = b"com.leo.finanzas/firma-apk/v1"
ITERACIONES = 600_000
ALIAS = b"finanzas"
LONGITUD_MINIMA = 20


def main() -> None:
    if len(sys.argv) != 2:
        sys.exit("Uso: llave_de_firma.py <salida.p12>")
    frase = os.environ.get("FIRMA_FRASE", "")
    if len(frase) < LONGITUD_MINIMA:
        sys.exit(f"FIRMA_FRASE debe tener al menos {LONGITUD_MINIMA} caracteres.")

    semilla = hashlib.pbkdf2_hmac("sha256", frase.encode("utf-8"), SAL, ITERACIONES, dklen=48)
    privada = int.from_bytes(semilla, "big") % (ORDEN_P256 - 1) + 1
    llave = ec.derive_private_key(privada, ec.SECP256R1())

    nombre = x509.Name([x509.NameAttribute(NameOID.COMMON_NAME, "Finanzas")])
    certificado = (
        x509.CertificateBuilder()
        .subject_name(nombre)
        .issuer_name(nombre)
        .public_key(llave.public_key())
        .serial_number(1)
        .not_valid_before(datetime.datetime(2026, 1, 1, tzinfo=datetime.timezone.utc))
        .not_valid_after(datetime.datetime(2076, 1, 1, tzinfo=datetime.timezone.utc))
        # Firma determinista: el certificado sale idéntico en cada compilación.
        .sign(llave, hashes.SHA256(), ecdsa_deterministic=True)
    )

    contenido = pkcs12.serialize_key_and_certificates(
        ALIAS,
        llave,
        certificado,
        None,
        serialization.BestAvailableEncryption(frase.encode("utf-8")),
    )
    with open(sys.argv[1], "wb") as archivo:
        archivo.write(contenido)

    huella = certificado.fingerprint(hashes.SHA256()).hex(":").upper()
    print(f"Huella SHA-256 del certificado: {huella}")


if __name__ == "__main__":
    main()
