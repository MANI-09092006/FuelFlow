# Deployment checklist

## Supabase
1. Create project and run both SQL scripts.
2. Create a dedicated Postgres login for the API with least privileges.
3. Verify network/SSL connection and grant only required schema/table permissions.
4. Add tested database-level authorization. Do not expose service-role credentials to the browser.

## Render (backend)
- Root directory: `backend`
- Build command: `mvn clean package`
- Start command: `java -jar target/fuelflow-api-1.0.0.jar`
- Environment variables: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGINS`
- Set `CORS_ORIGINS` to the exact Vercel URL.

## Vercel (frontend)
- Root directory: `frontend`
- Build command: `npm run build`
- Output directory: `dist`
- Environment variable: `VITE_API_URL=https://YOUR-RENDER-SERVICE.onrender.com/api`

## Final verification
Test login, all role restrictions, shift opening, lower reading rejection, calculation, submission, return, approval, immutability and database authorization from the public deployment. A successful build is not the same as a working deployed product.
