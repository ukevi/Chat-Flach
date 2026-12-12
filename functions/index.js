const { onRequest } = require("firebase-functions/v2/https");
const { defineSecret } = require("firebase-functions/params");
const admin = require("firebase-admin");

admin.initializeApp();

const magicHourApiKey = defineSecret("MAGIC_HOUR_API_KEY");
const geminiApiKey = defineSecret("GEMINI_API_KEY");
const MAGIC_HOUR_BASE_URL = "https://api.magichour.ai/v1";
const GEMINI_INTERACTIONS_BASE_URL = "https://generativelanguage.googleapis.com/v1beta";
const GEMINI_OMNI_MODEL = "gemini-omni-1.2-flash";

async function verifyClientRequest(req) {
  const appCheckToken = req.header("X-Firebase-AppCheck");
  const authHeader = req.header("Authorization") || "";
  const bearerToken = authHeader.startsWith("Bearer ")
    ? authHeader.slice(7).trim()
    : "";

  if (appCheckToken) {
    try {
      await admin.appCheck().verifyToken(appCheckToken);
      return true;
    } catch (err) {
      console.warn("App Check verification failed:", err.message);
    }
  }
  if (bearerToken) {
    try {
      await admin.auth().verifyIdToken(bearerToken);
      return true;
    } catch (err) {
      console.warn("Firebase Auth token verification failed:", err.message);
    }
  }
  return false;
}

/**
 * Server-side proxy for Magic Hour Text-to-Video & AI Image Generator APIs.
 * Stores MAGIC_HOUR_API_KEY exclusively in Firebase Secret Manager (never inside the Android APK).
 *
 * Routes:
 *   POST /text-to-video
 *   GET  /video-projects/:id
 *   POST /ai-image-generator
 *   GET  /image-projects/:id
 */
exports.magicHourProxy = onRequest(
  {
    region: "us-central1",
    secrets: [magicHourApiKey],
    timeoutSeconds: 60,
    cors: false,
  },
  async (req, res) => {
    try {
      const verified = await verifyClientRequest(req);

      if (!verified) {
        return res.status(401).json({
          error: "Unauthorized: valid Firebase App Check or Auth token required.",
        });
      }

      const apiKey = magicHourApiKey.value();
      if (!apiKey) {
        return res.status(503).json({
          error: "MAGIC_HOUR_API_KEY secret is not configured on the server.",
        });
      }

      const routePath = (req.path || "/").replace(/\/+$/, "");

      if (req.method === "POST" && routePath === "/text-to-video") {
        const upstream = await fetch(`${MAGIC_HOUR_BASE_URL}/text-to-video`, {
          method: "POST",
          headers: {
            Authorization: `Bearer ${apiKey}`,
            "Content-Type": "application/json",
          },
          body: JSON.stringify(req.body || {}),
        });
        const text = await upstream.text();
        res.status(upstream.status);
        res.setHeader(
          "Content-Type",
          upstream.headers.get("content-type") || "application/json"
        );
        return res.send(text);
      }

      if (req.method === "POST" && routePath === "/ai-image-generator") {
        const upstream = await fetch(`${MAGIC_HOUR_BASE_URL}/ai-image-generator`, {
          method: "POST",
          headers: {
            Authorization: `Bearer ${apiKey}`,
            "Content-Type": "application/json",
          },
          body: JSON.stringify(req.body || {}),
        });
        const text = await upstream.text();
        res.status(upstream.status);
        res.setHeader(
          "Content-Type",
          upstream.headers.get("content-type") || "application/json"
        );
        return res.send(text);
      }

      const videoProjectMatch = routePath.match(/^\/video-projects\/([A-Za-z0-9_-]+)$/);
      if (req.method === "GET" && videoProjectMatch) {
        const projectId = videoProjectMatch[1];
        const upstream = await fetch(
          `${MAGIC_HOUR_BASE_URL}/video-projects/${encodeURIComponent(projectId)}`,
          {
            method: "GET",
            headers: {
              Authorization: `Bearer ${apiKey}`,
            },
          }
        );
        const text = await upstream.text();
        res.status(upstream.status);
        res.setHeader(
          "Content-Type",
          upstream.headers.get("content-type") || "application/json"
        );
        return res.send(text);
      }

      const imageProjectMatch = routePath.match(/^\/image-projects\/([A-Za-z0-9_-]+)$/);
      if (req.method === "GET" && imageProjectMatch) {
        const projectId = imageProjectMatch[1];
        const upstream = await fetch(
          `${MAGIC_HOUR_BASE_URL}/image-projects/${encodeURIComponent(projectId)}`,
          {
            method: "GET",
            headers: {
              Authorization: `Bearer ${apiKey}`,
            },
          }
        );
        const text = await upstream.text();
        res.status(upstream.status);
        res.setHeader(
          "Content-Type",
          upstream.headers.get("content-type") || "application/json"
        );
        return res.send(text);
      }

      return res.status(404).json({ error: "Not found" });
    } catch (error) {
      console.error("magicHourProxy error:", error);
      return res.status(500).json({ error: error.message || "Internal proxy error" });
    }
  }
);

/**
 * Server-side proxy for Gemini Omni 1.2 Flash (gemini-omni-1.2-flash) via Interactions API.
 * Uses GEMINI_API_KEY from Firebase Secret Manager or falls back to Vertex AI ADC credentials.
 *
 * Routes:
 *   POST /interactions
 *   GET  /interactions/:id
 *   POST /interactions/:id/cancel
 *   GET  /download?url=...
 */
exports.geminiOmniProxy = onRequest(
  {
    region: "us-central1",
    secrets: [geminiApiKey],
    timeoutSeconds: 120,
    cors: false,
  },
  async (req, res) => {
    try {
      const verified = await verifyClientRequest(req);
      if (!verified) {
        return res.status(401).json({
          error: "Unauthorized: valid Firebase App Check or Auth token required.",
        });
      }

      let secretKey = "";
      try {
        secretKey = (geminiApiKey.value() || "").trim();
      } catch (_err) {
        secretKey = "";
      }
      const envKey = secretKey || (process.env.GEMINI_API_KEY || "").trim();
      const projectId = process.env.GCLOUD_PROJECT || process.env.GCP_PROJECT || "gen-lang-client-0627323728";

      let authHeaders = {};
      let baseUrl = GEMINI_INTERACTIONS_BASE_URL;

      if (envKey) {
        authHeaders = { "x-goog-api-key": envKey };
        baseUrl = GEMINI_INTERACTIONS_BASE_URL;
      } else {
        const tokenObj = await admin.credential.applicationDefault().getAccessToken();
        if (!tokenObj || !tokenObj.access_token) {
          return res.status(503).json({ error: "Firebase service credentials unavailable on server." });
        }
        authHeaders = { Authorization: `Bearer ${tokenObj.access_token}` };
        baseUrl = `https://aiplatform.googleapis.com/v1beta1/projects/${projectId}/locations/global`;
      }

      const routePath = (req.path || "/").replace(/\/+$/, "");

      if (req.method === "POST" && routePath === "/interactions") {
        const rawBody = req.body || {};
        const incomingFormat = rawBody.response_format || {};
        const bodyPayload = {
          ...rawBody,
          model: GEMINI_OMNI_MODEL,
          response_format: {
            type: "video",
            delivery: "uri",
            resolution: "1080p",
            aspect_ratio: "16:9",
            duration: "15s",
            ...incomingFormat,
          },
        };
        const upstream = await fetch(`${baseUrl}/interactions`, {
          method: "POST",
          headers: {
            ...authHeaders,
            "Content-Type": "application/json",
          },
          body: JSON.stringify(bodyPayload),
        });
        const text = await upstream.text();
        res.status(upstream.status);
        res.setHeader("Content-Type", upstream.headers.get("content-type") || "application/json");
        return res.send(text);
      }

      const interactionMatch = routePath.match(/^\/interactions\/([A-Za-z0-9_.-]+)$/);
      if (req.method === "GET" && interactionMatch) {
        const interactionId = interactionMatch[1];
        const upstream = await fetch(
          `${baseUrl}/interactions/${encodeURIComponent(interactionId)}`,
          {
            method: "GET",
            headers: authHeaders,
          }
        );
        const text = await upstream.text();
        res.status(upstream.status);
        res.setHeader("Content-Type", upstream.headers.get("content-type") || "application/json");
        return res.send(text);
      }

      const cancelMatch = routePath.match(/^\/interactions\/([A-Za-z0-9_.-]+)\/cancel$/);
      if (req.method === "POST" && cancelMatch) {
        const interactionId = cancelMatch[1];
        const upstream = await fetch(
          `${baseUrl}/interactions/${encodeURIComponent(interactionId)}/cancel`,
          {
            method: "POST",
            headers: authHeaders,
          }
        );
        const text = await upstream.text();
        res.status(upstream.status);
        res.setHeader("Content-Type", upstream.headers.get("content-type") || "application/json");
        return res.send(text);
      }

      if (req.method === "GET" && routePath === "/download") {
        const targetUrl = String(req.query.url || "").trim();
        const allowedHosts = [
          "https://generativelanguage.googleapis.com/",
          "https://aiplatform.googleapis.com/",
          "https://storage.googleapis.com/",
        ];
        if (!allowedHosts.some((prefix) => targetUrl.startsWith(prefix))) {
          return res.status(400).json({ error: "Invalid media URL host." });
        }
        const upstream = await fetch(targetUrl, {
          method: "GET",
          headers: targetUrl.startsWith("https://storage.googleapis.com/") ? {} : authHeaders,
        });
        if (!upstream.ok) {
          return res.status(upstream.status).send(await upstream.text());
        }
        const arrayBuf = await upstream.arrayBuffer();
        res.status(200);
        res.setHeader("Content-Type", upstream.headers.get("content-type") || "video/mp4");
        return res.send(Buffer.from(arrayBuf));
      }

      return res.status(404).json({ error: "Not found" });
    } catch (error) {
      console.error("geminiOmniProxy error:", error);
      return res.status(500).json({ error: error.message || "Internal Gemini Omni proxy error" });
    }
  }
);
