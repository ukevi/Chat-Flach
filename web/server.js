const http = require('http');
const fs = require('fs');
const path = require('path');

const PORT = 3000;
const APK_PATH = path.join(__dirname, 'ChatFlash.apk');

// HTML Landing Page
const htmlContent = `<!DOCTYPE html>
<html lang="ar" dir="rtl">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>Chat Flash | أسرع تطبيق ذكاء اصطناعي ومحادثات للأندرويد</title>
  <meta name="description" content="حمّل تطبيق Chat Flash للأندرويد: محادثات ذكية فائقة السرعة، توليد صور 8K، بحث مباشر على الويب، وتحدث حي بجميع لهجات ولغات العالم.">
  <meta property="og:title" content="Chat Flash | تطبيق الذكاء الاصطناعي للأندرويد">
  <meta property="og:description" content="تطبيق Chat Flash الذكي مع بحث الويب وتوليد الصور واللهجات العالمية. حمّل الآن برابط مباشر!">
  <meta property="og:type" content="website">
  <meta name="theme-color" content="#1A73E8">
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
  <link href="https://fonts.googleapis.com/css2?family=Cairo:wght@400;600;700;800;900&display=swap" rel="stylesheet">
  <style>
    * {
      box-sizing: border-box;
      margin: 0;
      padding: 0;
      font-family: 'Cairo', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
    }

    body {
      background: #0B0F19;
      color: #E2E8F0;
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      overflow-x: hidden;
      line-height: 1.6;
    }

    /* Background glow decorations */
    .bg-glow {
      position: fixed;
      top: -20%;
      left: 50%;
      transform: translateX(-50%);
      width: 800px;
      height: 500px;
      background: radial-gradient(circle, rgba(26, 115, 232, 0.25) 0%, rgba(156, 39, 176, 0.15) 50%, transparent 80%);
      filter: blur(80px);
      z-index: 0;
      pointer-events: none;
    }

    .container {
      max-width: 960px;
      margin: 0 auto;
      padding: 24px 20px;
      position: relative;
      z-index: 1;
      width: 100%;
    }

    /* Navbar */
    header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 16px 0 32px;
    }

    .logo-container {
      display: flex;
      align-items: center;
      gap: 12px;
      text-decoration: none;
    }

    .logo-badge {
      width: 44px;
      height: 44px;
      background: linear-gradient(135deg, #1A73E8, #9C27B0, #EA4335);
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      box-shadow: 0 4px 18px rgba(26, 115, 232, 0.4);
    }

    .logo-text h1 {
      font-size: 22px;
      font-weight: 800;
      color: #FFFFFF;
      letter-spacing: -0.5px;
    }

    .logo-text span {
      font-size: 11px;
      color: #94A3B8;
      display: block;
      margin-top: -3px;
    }

    .version-tag {
      background: rgba(26, 115, 232, 0.15);
      border: 1px solid rgba(26, 115, 232, 0.4);
      color: #60A5FA;
      padding: 6px 14px;
      border-radius: 20px;
      font-size: 12px;
      font-weight: 700;
    }

    /* Hero Section */
    .hero {
      text-align: center;
      padding: 30px 10px 40px;
    }

    .pill-badge {
      display: inline-flex;
      align-items: center;
      gap: 8px;
      background: rgba(255, 255, 255, 0.06);
      border: 1px solid rgba(255, 255, 255, 0.12);
      padding: 6px 16px;
      border-radius: 30px;
      font-size: 13px;
      color: #CBD5E1;
      margin-bottom: 24px;
    }

    .hero h2 {
      font-size: clamp(28px, 5vw, 46px);
      font-weight: 900;
      line-height: 1.25;
      color: #FFFFFF;
      margin-bottom: 18px;
    }

    .hero h2 span {
      background: linear-gradient(135deg, #60A5FA, #C084FC, #F472B6);
      -webkit-background-clip: text;
      -webkit-text-fill-color: transparent;
    }

    .hero p {
      font-size: clamp(15px, 2vw, 18px);
      color: #94A3B8;
      max-width: 680px;
      margin: 0 auto 32px;
    }

    /* CTA Buttons */
    .cta-group {
      display: flex;
      flex-wrap: wrap;
      justify-content: center;
      gap: 16px;
      margin-bottom: 24px;
    }

    .btn-download {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 12px;
      background: linear-gradient(135deg, #1A73E8 0%, #2563EB 100%);
      color: #FFFFFF;
      padding: 16px 36px;
      border-radius: 16px;
      font-size: 18px;
      font-weight: 800;
      text-decoration: none;
      box-shadow: 0 10px 30px rgba(37, 99, 235, 0.4), inset 0 1px 0 rgba(255, 255, 255, 0.2);
      transition: all 0.25s ease;
      border: none;
      cursor: pointer;
    }

    .btn-download:hover {
      transform: translateY(-2px);
      box-shadow: 0 14px 38px rgba(37, 99, 235, 0.55);
    }

    .btn-copy {
      display: inline-flex;
      align-items: center;
      justify-content: center;
      gap: 10px;
      background: rgba(255, 255, 255, 0.06);
      border: 1px solid rgba(255, 255, 255, 0.15);
      color: #E2E8F0;
      padding: 16px 24px;
      border-radius: 16px;
      font-size: 15px;
      font-weight: 700;
      text-decoration: none;
      cursor: pointer;
      transition: all 0.2s ease;
    }

    .btn-copy:hover {
      background: rgba(255, 255, 255, 0.12);
      border-color: rgba(255, 255, 255, 0.3);
    }

    .apk-meta {
      font-size: 13px;
      color: #64748B;
      display: flex;
      align-items: center;
      justify-content: center;
      gap: 12px;
      margin-bottom: 40px;
    }

    .apk-meta span {
      display: inline-flex;
      align-items: center;
      gap: 4px;
    }

    /* Live Features Grid */
    .features-title {
      font-size: 22px;
      font-weight: 800;
      text-align: center;
      margin-bottom: 24px;
      color: #F8FAFC;
    }

    .features-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
      gap: 18px;
      margin-bottom: 48px;
    }

    .feature-card {
      background: rgba(30, 41, 59, 0.5);
      border: 1px solid rgba(255, 255, 255, 0.08);
      border-radius: 20px;
      padding: 24px;
      backdrop-filter: blur(12px);
      transition: transform 0.2s ease, border-color 0.2s ease;
    }

    .feature-card:hover {
      transform: translateY(-3px);
      border-color: rgba(96, 165, 250, 0.4);
    }

    .feature-icon {
      width: 48px;
      height: 48px;
      border-radius: 14px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 24px;
      margin-bottom: 16px;
      background: rgba(255, 255, 255, 0.06);
    }

    .feature-card h3 {
      font-size: 17px;
      font-weight: 700;
      color: #FFFFFF;
      margin-bottom: 8px;
    }

    .feature-card p {
      font-size: 13px;
      color: #94A3B8;
      line-height: 1.6;
    }

    /* Installation steps */
    .install-box {
      background: linear-gradient(180deg, rgba(30, 41, 59, 0.7) 0%, rgba(15, 23, 42, 0.8) 100%);
      border: 1px solid rgba(255, 255, 255, 0.1);
      border-radius: 24px;
      padding: 32px 24px;
      margin-bottom: 48px;
    }

    .install-box h3 {
      font-size: 20px;
      font-weight: 800;
      color: #FFFFFF;
      text-align: center;
      margin-bottom: 24px;
    }

    .steps-list {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
      gap: 20px;
    }

    .step-item {
      display: flex;
      align-items: flex-start;
      gap: 14px;
    }

    .step-number {
      width: 32px;
      height: 32px;
      border-radius: 50%;
      background: #1A73E8;
      color: #FFFFFF;
      font-weight: 800;
      display: flex;
      align-items: center;
      justify-content: center;
      flex-shrink: 0;
      font-size: 14px;
    }

    .step-text h4 {
      font-size: 15px;
      font-weight: 700;
      color: #F1F5F9;
      margin-bottom: 4px;
    }

    .step-text p {
      font-size: 12px;
      color: #94A3B8;
    }

    /* Share Section */
    .share-box {
      text-align: center;
      background: rgba(15, 23, 42, 0.6);
      border: 1px solid rgba(255, 255, 255, 0.08);
      border-radius: 20px;
      padding: 24px;
      margin-bottom: 40px;
    }

    .share-box h4 {
      font-size: 16px;
      font-weight: 700;
      color: #FFFFFF;
      margin-bottom: 14px;
    }

    .social-share-buttons {
      display: flex;
      flex-wrap: wrap;
      justify-content: center;
      gap: 10px;
    }

    .social-btn {
      padding: 10px 18px;
      border-radius: 12px;
      font-size: 13px;
      font-weight: 700;
      color: #FFFFFF;
      text-decoration: none;
      display: inline-flex;
      align-items: center;
      gap: 8px;
      transition: opacity 0.2s;
    }

    .social-btn:hover {
      opacity: 0.9;
    }

    .btn-wa { background: #25D366; }
    .btn-tg { background: #229ED9; }
    .btn-x { background: #0F1419; border: 1px solid rgba(255, 255, 255, 0.2); }

    /* Footer */
    footer {
      text-align: center;
      padding: 24px 0 36px;
      font-size: 13px;
      color: #64748B;
      border-top: 1px solid rgba(255, 255, 255, 0.06);
      margin-top: auto;
    }

    /* Toast Notification */
    #toast {
      visibility: hidden;
      min-width: 250px;
      background-color: #10B981;
      color: #fff;
      text-align: center;
      border-radius: 12px;
      padding: 12px 20px;
      position: fixed;
      z-index: 100;
      bottom: 30px;
      left: 50%;
      transform: translateX(-50%);
      font-size: 14px;
      font-weight: 700;
      box-shadow: 0 8px 24px rgba(0, 0, 0, 0.4);
    }

    #toast.show {
      visibility: visible;
      animation: fadein 0.4s, fadeout 0.4s 2.5s;
    }

    @keyframes fadein {
      from { bottom: 10px; opacity: 0; }
      to { bottom: 30px; opacity: 1; }
    }

    @keyframes fadeout {
      from { bottom: 30px; opacity: 1; }
      to { bottom: 10px; opacity: 0; }
    }
  </style>
</head>
<body>
  <div class="bg-glow"></div>
  <div class="container">
    <header>
      <a href="/" class="logo-container">
        <div class="logo-badge">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none">
            <path d="M13 2L3 14H12L11 22L21 10H12L13 2Z" fill="white" stroke="white" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </div>
        <div class="logo-text">
          <h1>Chat Flash</h1>
          <span>الذكاء الاصطناعي الأسرع في جيبك</span>
        </div>
      </a>
      <div class="version-tag">إصدار الأندرويد v2.0</div>
    </header>

    <main>
      <section class="hero">
        <div class="pill-badge">
          ✨ مدعوم بمحركات Google Gemini و Veo 3.1
        </div>
        <h2>
          رفيقك الذكي لكل محادثة،<br>
          <span>توليد صور 8K وبحث فوري على الويب</span>
        </h2>
        <p>
          تطبيق أندرويد متكامل يجمع بين قوة الذكاء الاصطناعي التوليدي، إمكانية التحدث بجميع لهجات العالم، والبحث المباشر عن صفحات الويب ومصادر الأخبار الموثوقة.
        </p>

        <div class="cta-group">
          <a href="/ChatFlash.apk" download="ChatFlash.apk" class="btn-download">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"></path>
              <polyline points="7 10 12 15 17 10"></polyline>
              <line x1="12" y1="15" x2="12" y2="3"></line>
            </svg>
            تحميل التطبيق الآن (APK مباشر)
          </a>
          <button onclick="copyShareLink()" class="btn-copy">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <rect x="9" y="9" width="13" height="13" rx="2" ry="2"></rect>
              <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"></path>
            </svg>
            نسخ رابط المشاركة
          </button>
        </div>

        <div class="apk-meta">
          <span>📱 متوافق مع Android 8.0 فما فوق</span>
          <span>•</span>
          <span>📦 الحجم: ~26 ميغابايت</span>
          <span>•</span>
          <span>🛡️ آمن وخالٍ تماماً من الإعلانات</span>
        </div>
      </section>

      <section>
        <h3 class="features-title">أهم ميزات تطبيق Chat Flash</h3>
        <div class="features-grid">
          <div class="feature-card">
            <div class="feature-icon">🌐</div>
            <h3>البحث المباشر على الويب</h3>
            <p>يظهر مؤشر "جاري البحث على الويب" فورياً، ويجلب لك بطاقات تفاعلية لأحدث صفحات الويب والمواقع المعتمدة مع روابط مباشرة للمتصفح.</p>
          </div>

          <div class="feature-card">
            <div class="feature-icon">🎨</div>
            <h3>استوديو توليد الصور 8K</h3>
            <p>حوّل أي فكرة أو وصف إلى لوحة فنية فائقة الواقعية بأبعاد ونسب عرض مختلفة مع حفظها بضغطة زر واحدة داخل جهازك.</p>
          </div>

          <div class="feature-card">
            <div class="feature-icon">🗣️</div>
            <h3>محادثة صوتية حية (Gemini Live)</h3>
            <p>تحدث بالصوت بشكل فوري بدون انتظار، مع استجابة طبيعية وسلسة تقاطع وتستمع لك بذكاء واحترافية.</p>
          </div>

          <div class="feature-card">
            <div class="feature-icon">🌍</div>
            <h3>جميع لغات ولهجات العالم</h3>
            <p>اختر لهجتك المفضلة (المصرية، السعودية، العراقية، الشامية، المغربية...) وتحدث مع الذكاء الاصطناعي وكأنه ابن بلدك.</p>
          </div>

          <div class="feature-card">
            <div class="feature-icon">🧠</div>
            <h3>الذاكرة الذكية المستمرة</h3>
            <p>يحفظ Chat Flash تفضيلاتك ومعلوماتك المهمة محلياً ليعطيك إجابات مخصصة بدقة في كل محادثة جديدة.</p>
          </div>

          <div class="feature-card">
            <div class="feature-icon">📎</div>
            <h3>تحليل الوسائط والملفات</h3>
            <p>أرفق صوراً، مقاطع فيديو، تسجيلات صوتية، أو مستندات PDF وسيقوم التطبيق بتلخيصها وتحليلها فورياً.</p>
          </div>
        </div>
      </section>

      <section class="install-box">
        <h3>كيفية تثبيت التطبيق على هاتفك الأندرويد</h3>
        <div class="steps-list">
          <div class="step-item">
            <div class="step-number">1</div>
            <div class="step-text">
              <h4>اضغط على زر التحميل</h4>
              <p>حمّل ملف ChatFlash.apk مباشرة على هاتفك.</p>
            </div>
          </div>
          <div class="step-item">
            <div class="step-number">2</div>
            <div class="step-text">
              <h4>افتح الملف المُنزل</h4>
              <p>اضغط على الملف من شريط الإشعارات أو مجلد التنزيلات.</p>
            </div>
          </div>
          <div class="step-item">
            <div class="step-number">3</div>
            <div class="step-text">
              <h4>اختر "تثبيت" (Install)</h4>
              <p>وافق على التثبيت وافتح Chat Flash واستمتع بالذكاء الاصطناعي!</p>
            </div>
          </div>
        </div>
      </section>

      <section class="share-box">
        <h4>شارك التطبيق مع أصدقائك عبر المنصات:</h4>
        <div class="social-share-buttons">
          <a id="waShare" href="#" target="_blank" class="social-btn btn-wa">واتساب WhatsApp</a>
          <a id="tgShare" href="#" target="_blank" class="social-btn btn-tg">تيليجرام Telegram</a>
          <a id="xShare" href="#" target="_blank" class="social-btn btn-x">منصة X (تويتر)</a>
        </div>
      </section>
    </main>

    <footer>
      <p>© 2026 تطبيق Chat Flash للأندرويد. جميع الحقوق محفوظة.</p>
    </footer>
  </div>

  <div id="toast">تم نسخ رابط التطبيق بنجاح! 📋</div>

  <script>
    const currentUrl = window.location.href;
    const shareMessage = "⚡ حمّل الآن تطبيق Chat Flash للأندرويد: أسرع ذكاء اصطناعي، توليد صور 8K، وبحث مباشر على الويب! رابط التحميل: " + currentUrl;

    document.getElementById('waShare').href = "https://api.whatsapp.com/send?text=" + encodeURIComponent(shareMessage);
    document.getElementById('tgShare').href = "https://t.me/share/url?url=" + encodeURIComponent(currentUrl) + "&text=" + encodeURIComponent(shareMessage);
    document.getElementById('xShare').href = "https://twitter.com/intent/tweet?text=" + encodeURIComponent(shareMessage);

    function copyShareLink() {
      navigator.clipboard.writeText(currentUrl).then(() => {
        showToast();
      }).catch(() => {
        const dummy = document.createElement("input");
        document.body.appendChild(dummy);
        dummy.value = currentUrl;
        dummy.select();
        document.execCommand("copy");
        document.body.removeChild(dummy);
        showToast();
      });
    }

    function showToast() {
      const toast = document.getElementById("toast");
      toast.className = "show";
      setTimeout(() => { toast.className = toast.className.replace("show", ""); }, 3000);
    }
  </script>
</body>
</html>`;

const server = http.createServer((req, res) => {
  const url = req.url.split('?')[0];

  // Route: APK download
  if (
    url === '/ChatFlash.apk' ||
    url === '/chat-flash.apk' ||
    url === '/chat-flach.apk' ||
    url === '/app-debug.apk' ||
    url === '/download'
  ) {
    if (fs.existsSync(APK_PATH)) {
      const stat = fs.statSync(APK_PATH);
      res.writeHead(200, {
        'Content-Type': 'application/vnd.android.package-archive',
        'Content-Disposition': 'attachment; filename="ChatFlash.apk"',
        'Content-Length': stat.size,
        'Cache-Control': 'no-cache'
      });
      const readStream = fs.createReadStream(APK_PATH);
      readStream.pipe(res);
      return;
    } else {
      res.writeHead(404, { 'Content-Type': 'text/plain; charset=utf-8' });
      res.end('ملف الـ APK غير متاح حالياً.');
      return;
    }
  }

  // Health check endpoint
  if (url === '/health') {
    res.writeHead(200, { 'Content-Type': 'application/json' });
    res.end(JSON.stringify({ status: 'ok', app: 'Chat Flash' }));
    return;
  }

  // Route: Main Landing Page
  res.writeHead(200, {
    'Content-Type': 'text/html; charset=utf-8',
    'Cache-Control': 'no-cache'
  });
  res.end(htmlContent);
});

server.listen(PORT, '0.0.0.0', () => {
  console.log(`Chat Flash Web Server running on port ${PORT}`);
});
