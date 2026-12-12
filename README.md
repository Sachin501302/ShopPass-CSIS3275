# ShopPass (CSIS 3275)

Student: Sachin Dogra (300412944)

Workshop booking app where a bay is reserved only if the member's safety certifications cover every tool for the whole session.

## Stack
- Backend: Java Spring Boot (REST, JWT, JPA, H2) on port 8088
- Frontend: Vue 3 + Vite on port 5173

## Run
```powershell
.\start-shoppass.ps1
```
Or separately:
```bash
cd backend && mvn spring-boot:run
cd frontend && npm run dev
```

Open http://127.0.0.1:5173

## Demo accounts (password: password123)
- maya@shoppass.local — member with Hot Work
- jordan@shoppass.local — member (wood cert expiring soon)
- riley@shoppass.local — member with no certs
- supervisor@shoppass.local — supervisor
- admin@shoppass.local — administrator
