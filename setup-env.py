from pathlib import Path
import secrets, base64
p = Path('.env')
if p.exists(): raise SystemExit('.env already exists')
s = Path('.env.example').read_text().replace('POSTGRES_PASSWORD=replace_me','POSTGRES_PASSWORD='+secrets.token_hex(24)).replace('replace_with_base64_key',base64.b64encode(secrets.token_bytes(48)).decode()).replace('BOOTSTRAP_ADMIN_PASSWORD=replace_me','BOOTSTRAP_ADMIN_PASSWORD=Aa1!'+secrets.token_hex(12))
p.write_text(s)

print('Created .env; see BOOTSTRAP_ADMIN_PASSWORD for initial login.')
