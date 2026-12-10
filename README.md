# PawCare

PawCare is a frontend-only pet care management website built with HTML, CSS, and JavaScript. It runs in the browser without a server, account, API, database, Java, or build step.

## Run with VS Code Live Server

1. Open this folder in VS Code and install the **Live Server** extension if needed.
2. In Explorer, open `src/main/resources/static/index.html`.
3. Right-click the file and choose **Open with Live Server**, or select **Go Live** in the status bar.
4. The site opens in your browser. No backend process or database setup is required.

Use Live Server rather than opening the file directly so browser local storage works consistently. Your records stay in the same browser and site origin used by Live Server.

## Features

- Pet profiles with search, animal-type filtering, image URLs, and add, edit, view, and delete actions.
- Feeding, veterinary appointments, reminders, medical and health records, grooming, food inventory, expenses, and daily care checklist.
- Dynamic dashboard counts, upcoming activities, overdue reminder and low-stock warnings, expense charts, and pet weight history.
- Demo sample data on first launch, clearly marked separately from records you create.
- Automatic browser `localStorage` persistence and a confirmed **Reset demo data** option in Settings.
- Responsive layouts, form validation, safe text rendering, and confirmation before deleting records.

## Data and privacy

The website stores its data in `localStorage` in your browser. It does not send pet or care records to a PawCare server. Clearing the browser's site data will remove saved records. Photo URLs and the optional fonts and icons are loaded from their respective external URLs.

The AI Assistant navigation item provides simple, local general-care guidance only; it does not call an AI service or provide veterinary diagnoses.
