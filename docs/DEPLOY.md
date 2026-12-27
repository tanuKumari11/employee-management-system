# Role Flow ko live karo (₹0)

JobCheck wala hi TiDB cluster aur Render account use hoga. Koi site card maange toh mat daalna.

1. Render kholo: **New → Blueprint**, phir repo `employee-management-system` chuno.
2. Render teen values maangega:

| Naam | Value |
|---|---|
| `DB_URL` | `jdbc:mysql://HOST:4000/roleflow?sslMode=VERIFY_IDENTITY&createDatabaseIfNotExist=true` |
| `DB_USER` | TiDB ka username (JobCheck wala) |
| `DB_PASSWORD` | TiDB ka password (JobCheck wala) |

`HOST` ki jagah wahi host daalo jo JobCheck ke `DB_URL` mein hai.

> **Dhyan do:** naam `roleflow` hi rakhna, `jobcheck` nahi. Demo mode har start par is database ka saara data mita deta hai.

3. **Apply** dabao aur 10 minute ruko.
4. https://roleflow-tanu-api.onrender.com/api/health kholo. `{"status":"UP"}` dikhna chahiye.
5. https://roleflow-tanu.onrender.com kholo aur ek card chuno. Yeh link recruiter ko dena hai.

## Problem aaye toh

| Kya dikha | Kya karna |
|---|---|
| Link ke naam mein extra letters aa gaye | Naam pehle se kisi ne le rakha hai. `render.yaml` mein `FRONTEND_URL` aur `NEXT_PUBLIC_API_URL` naye links se badlo. |
| "Opening the office" khatam nahi hota | Render mein `roleflow-tanu-api` ke **Logs** dekho |
| Logs mein `Access denied` | `DB_USER` aur `DB_PASSWORD` dobara copy karo |
