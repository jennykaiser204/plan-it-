## Plan-it - Der digitale Stundenplanner

Plan-it ist ein digitaler Studienplaner, 
mit dem Studierende ihren Stundenplan, Prüfungen und Hausaufgaben übersichtlich an einem Ort verwalten können.

### Milestone 3 auf Render

Die Datei `render.yaml` definiert das Vue-Frontend als statische Website und das Spring-Boot-Backend als kostenlosen Docker-Webdienst in Frankfurt. Lege im [Render-Dashboard](https://dashboard.render.com/) unter **New → Blueprint** einen Blueprint für dieses GitHub-Repository und den Branch mit `render.yaml` an.

Das Frontend übernimmt beim Build die öffentliche Backend-URL und lädt beim Öffnen die Veranstaltungsliste über `GET /api/v1/events`. Der Link zur API ergibt sich aus der öffentlichen Backend-URL und diesem Pfad. Falls Render der statischen Website eine abweichende URL zuweist, trage diese in `render.yaml` unter `APP_CORS_ALLOWED_ORIGINS` ein.

Das Profil `render` startet das Backend mit den vorhandenen Beispielterminen ohne PostgreSQL. Mit diesen PowerShell-Befehlen startest du das Backend lokal.

```powershell
$env:SPRING_PROFILES_ACTIVE = 'render'
.\gradlew.bat bootRun
```

Starte in einem zweiten Terminal `npm ci` und `npm run dev` im Ordner `frontend`. Das Frontend verwendet lokal standardmäßig `http://localhost:8080`.
