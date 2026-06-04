# Google Play — listing & declaration answers

Copy-paste-ready answers for the Play Console questionnaires, tailored to this
app. The guiding fact for every form: **the app collects no personal data, has
no accounts/ads/analytics/third-party SDKs, stores all configuration on-device,
and only sends requests to the endpoint the user configures.**

> Treat this as guidance — you are responsible for the final declarations. Update
> any answer if you add features (analytics, ads, accounts, crash reporting, etc.).

---

## Privacy policy URL

Host the policy on the `gh-pages` branch via **Settings → Pages → Build and
deployment → Source: Deploy from a branch → `gh-pages` / root**. The URL is then:

```
https://<your-github-username>.github.io/<your-repo-name>/privacy-policy.html
```

Paste that into **Play Console → App content → Privacy policy**.

---

## Data safety form

**Does your app collect or share any of the required user data types?** → **No.**

Rationale (Play's definition of "collect" = transmitted off the device): the app
transmits no user data to the developer or any third party. Configuration the
user enters (endpoint URLs, mock MSISDN/network/service codes, macros) is stored
**only on the device**, which Play does not count as collection or sharing.

If the form still asks the follow-ups, answer:

| Question | Answer |
| --- | --- |
| Data collected | None |
| Data shared | None |
| Is data processed ephemerally? | Not applicable (no data collected) |
| Data encrypted in transit | Yes — requests use HTTPS when the user configures an HTTPS endpoint (cleartext is only for local `10.0.2.2` loopback testing) |
| Can users request data deletion? | Yes — uninstalling the app, or clearing app storage, removes all local data |

> Note: requests the app sends go to the **user-configured** test endpoint, not to
> the developer. The data-safety form covers data *your app* collects/shares with
> you or third parties, which is none.

---

## App access (login)

**Are all or some features restricted by login/special access?**
→ **All functionality is available without any special access.** No login, no
account, no credentials, no geo/membership gating. (No instructions/demo account
required for review.)

---

## Ads

**Does your app contain ads?** → **No.**

---

## Content rating questionnaire (IARC)

Category: **Utility, Productivity, Communication or Other → Tool / Utility.**

Answer **No** to every content question, including:

- Violence, scary content, or realistic violence → No
- Sexual or suggestive content / nudity → No
- Profanity or crude humour → No
- References to drugs, alcohol or tobacco → No
- Gambling or simulated gambling → No
- User-generated content / social features / user interaction → No
- Sharing user location → No
- Digital purchases → No

Expected result: **Everyone / PEGI 3** (lowest rating).

---

## Target audience and content

- **Target age group:** 18 and over (it is a developer/testing utility).
- **Appeals to children?** → No.
- Because no age band under 13 is selected, Google **Families / Designed for
  Families** requirements do not apply.

---

## Other "App content" declarations

| Section | Answer |
| --- | --- |
| Government app | No |
| Financial features (loans, payments, crypto, etc.) | No — the app *simulates/tests* USSD flows but is not itself a financial product or wallet |
| Health apps | No |
| News app | No |
| COVID-19 contact tracing/status | No |
| Data safety — security review (MASA) | Not required |
| Uses advertising ID | No |

---

## Suggested store listing

- **App name:** USSD Mobile Simulator
- **Category:** Tools
- **Short description (≤ 80 chars):**
  `Locally test and debug USSD workflows against any gateway.`
- **Full description (starter):**

  > USSD Mobile Simulator is a developer tool for building and debugging USSD
  > workflows. It mimics a real subscriber's interaction with a USSD gateway and
  > pairs it with a developer console.
  >
  > • Three protocol engines — Africa's Talking, MTN Direct and Airtel Direct —
  >   plus a configurable custom JSON/regex mapper.
  > • High-fidelity USSD dialog that switches between CON (input) and END states.
  > • Network interceptor with synthetic latency and HTTP/socket fault injection.
  > • Real-time request/response trace log with copyable payloads.
  > • Time-travel debugging and saved automation macros.
  > • All configuration stays on your device — no accounts, no tracking, no ads.

- **Contact email:** identumu@gmail.com
- **Privacy policy:** the GitHub Pages URL above.

---

## Pre-launch checklist

1. Enable GitHub Pages for the `gh-pages` branch; confirm the privacy URL loads.
2. Complete the **Data safety**, **Content rating**, **Target audience**, **Ads**
   and **App access** sections in Play Console.
3. Add the privacy policy URL.
4. Upload the first AAB manually (see `docs/RELEASING.md`), then let the release
   workflow handle subsequent uploads.
