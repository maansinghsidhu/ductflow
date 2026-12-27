# Informativa sulla Privacy — DuctFlow (`com.northfield.ductflow`)

**Data di Entrata in Vigore:** 1 gennaio 2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, Regno Unito  
**Contatto di Supporto:** `maanindersinghsidhu@gmail.com` · `+447821354276`  
**URL della Politica Online:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#ductflow)

---

## 1. Architettura Offline e Archiviazione Locale

DuctFlow opera al **100% offline** per impostazione predefinita. Tutte le piante residenziali, i blocchi termici delle stanze, i calcoli di carico HVAC, i programmi condotti Manual D, le preferenze e i report generati (CSV, JSON e PDF di permesso) vengono archiviati localmente sul dispositivo tramite Android Room (SQLite) e Jetpack DataStore. Non raccogliamo analisi, telemetria comportamentale o identificatori pubblicitari.

## 2. Sincronizzazione Cloud e Autenticazione Opzionali

Se scegli di attivare l'**Accesso Google Opzionale** in **Impostazioni e Sincronizzazione**:
- L'autenticazione utilizza Android Credential Manager e Firebase Identity Platform (tenant `ductflow-xfkfg`) rigorosamente per associare i tuoi lavori residenziali salvati al tuo account.
- I documenti di progetto residenziali sincronizzati sono archiviati in un database Cloud Firestore isolato (`ductflow`) accessibile solo dall'UID del tuo utente autenticato.
- Gli strumenti ingegneristici principali Manual J e Manual D rimangono utilizzabili al 100% senza effettuare l'accesso.

## 3. Scanner IA Piante e Programma Finestre

Quando selezioni esplicitamente un'immagine tramite il **Selettore Foto Android** (senza permessi) all'interno dello **Scanner Piante IA** (funzionalità Pro):
- La foto della pianta o del programma finestre selezionata viene trasmessa in modo sicuro via HTTPS a **Firebase AI Logic (`gemini-2.5-flash`)** esclusivamente per estrarre dimensioni strutturate delle stanze, superfici vetrate, valori R e raccomandazioni di portata d'aria.
- Le immagini non vengono mai consultate in background e non viene richiesta alcuna autorizzazione di archiviazione estesa (`READ_MEDIA_IMAGES`).

## 4. Abbonamenti e Fatturazione Google Play

Gli abbonamenti Pro (`ductflow_pro_monthly`, `ductflow_pro_yearly` e `ductflow_pro_lifetime`) sono elaborati in modo sicuro da **Google Play Billing**. DuctFlow non vede, raccoglie o memorizza mai i dati della tua carta di pagamento o della banca.

## 5. Esportazione Dati, Eliminazione e Contatto

Puoi esportare i tuoi dati in qualsiasi momento in formati aperti CSV, JSON o PDF, oppure eliminare progetti/stanze direttamente all'interno dell'app. Per richiedere l'eliminazione dei dati di progetto sincronizzati sul cloud o porre domande sulla privacy, contatta `maanindersinghsidhu@gmail.com`.
