# Bharat Browser — Data Sources & Official Portals

Bharat Browser curates direct links to official Indian public services, educational portals, and agricultural resources in **Government Hub**, **Student Mode**, and **Farmer Mode**.

> **Disclaimer:** Bharat Browser is an independent, open-source browser and is **not** affiliated with, endorsed by, or operated by the Government of India or any state government agency. All portals open directly from their official public domains in the user's WebView.

---

## 1. Domain Verification Policy

In `com.bharat.browser.core.security.UrlValidator.isGovernmentUrl(url)`:

- Only `http` / `https` URLs without `userInfo` (`@` spoofing) are accepted.
- Hosts are normalized via `IDN.toASCII` and matched strictly at exact or subdomain boundaries against:
  - `gov.in`
  - `nic.in`
  - `mil.in`
  - `mygov.in`
  - `sansad.in`
  - `gov`

This prevents lookalike domains (e.g., `india-gov.in.evil.com` or `https://india.gov.in@evil.com`) from receiving verified government badges.

---

## 2. Government Hub Portals

### Identity & Documents
- **DigiLocker**: `https://www.digilocker.gov.in` — Digital document wallet for Aadhaar, PAN, driving licenses, and mark sheets.
- **UIDAI / myAadhaar**: `https://myaadhaar.uidai.gov.in` — Aadhaar download, PVC card order, and verification services.
- **National Portal of India**: `https://www.india.gov.in` — Central gateway to Indian government ministries and citizen services.
- **Passport Seva**: `https://www.passportindia.gov.in` — Passport application and appointment portal.

### Travel & Railways
- **IRCTC**: `https://www.irctc.co.in` — Indian Railways ticket booking (commercial PSU portal).
- **National Train Enquiry System (NTES)**: `https://enquiry.indianrail.gov.in` — Live train running status.
- **Parivahan Sewa**: `https://parivahan.gov.in` — Driving licence, RC status, and Vahan/Sarathi services.

### Finance & Tax
- **Income Tax e-Filing**: `https://www.incometax.gov.in` — ITR filing, PAN-Aadhaar linking, and tax services.
- **GST Portal**: `https://www.gst.gov.in` — Goods and Services Tax registration and returns.
- **NPCI / BHIM UPI Info**: `https://www.npci.org.in` — Official UPI and digital payment network information.

### Welfare & Citizen Services
- **UMANG**: `https://web.umang.gov.in` — Unified Mobile Application for New-age Governance.
- **MyGov India**: `https://www.mygov.in` — Citizen engagement and public consultation platform.
- **EPFO**: `https://www.epfindia.gov.in` — Provident fund passbook, UAN, and claims.
- **PM-JAY (Ayushman Bharat)**: `https://pmjay.gov.in` — Beneficiary eligibility and hospital empanelment.

---

## 3. Student Mode Educational Resources

- **NCERT Textbooks & ePathshala**: `https://ncert.nic.in` / `https://epathshala.nic.in` — Free digital textbooks for Classes 1–12.
- **DIKSHA**: `https://diksha.gov.in` — National digital infrastructure for school education.
- **SWAYAM**: `https://swayam.gov.in` — Free MOOCs and higher education courses.
- **National Scholarship Portal (NSP)**: `https://scholarships.gov.in` — Central and state scholarship applications.
- **NTA (National Testing Agency)**: `https://www.nta.ac.in` — Entrance exam notifications (JEE, NEET, CUET, UGC-NET).

---

## 4. Farmer Mode Data Sources

### Weather & Agro-Meteorology
- **India Meteorological Department (IMD)**: `https://mausam.imd.gov.in` — Official district-level weather forecasts, warnings, and agro-met advisories.
- **Meghdoot / Gramin Krishi Mausam Sewa**: Agrometeorological crop-weather bulletins published through IMD/ICAR.

### Mandi Prices & Markets
- **Agmarknet**: `https://agmarknet.gov.in` — Daily wholesale agricultural commodity arrivals and mandi prices across states and districts.
- **e-NAM (National Agriculture Market)**: `https://www.enam.gov.in` — Pan-India electronic trading portal and mandi price discovery.
- **Open Government Data (OGD) Platform India**: `https://data.gov.in` — Public datasets for mandi prices and MSP records (requires an API key if integrated via REST).

### Crop Advisories, Soil & Farmer Schemes
- **PM-KISAN**: `https://pmkisan.gov.in` — Beneficiary status, e-KYC, and installment tracking.
- **PMFBY (Pradhan Mantri Fasal Bima Yojana)**: `https://pmfby.gov.in` — Crop insurance status and premium calculator.
- **Soil Health Card**: `https://soilhealth.dac.gov.in` — District soil nutrient profiles and fertilizer recommendations.
- **Kisan Suvidha / Farmers' Portal**: `https://farmer.gov.in` — Crop management, MSP rates, and package of practices.
- **Kisan Call Centre**: Toll-free helpline `1800-180-1551` (22 local languages).
