// When the keyboard opens the page gets shorter. Bring the box you tapped to the middle of what is left, like other mobile browsers do.
(function () {
  function isField(e) {
    if (!e) return false;
    var t = e.tagName;
    return t === 'INPUT' || t === 'TEXTAREA' || t === 'SELECT' || e.isContentEditable;
  }
  function bring() {
    var e = document.activeElement;
    if (!isField(e)) return;
    try { e.scrollIntoView({ block: 'center', inline: 'nearest', behavior: 'instant' }); } catch (_) { try { e.scrollIntoView(); } catch (__) {} }
  }
  document.addEventListener('focusin', function () { setTimeout(bring, 250); setTimeout(bring, 650); }, true);
  window.addEventListener('resize', function () { setTimeout(bring, 60); });
  if (window.visualViewport) window.visualViewport.addEventListener('resize', function () { setTimeout(bring, 60); });
})();

// The shape of a video that goes full screen. The browser engine only reports it for videos with sound.
(function () {
  function tell(v) {
    if (v.videoWidth > 0 && v.videoHeight > 0 && document.fullscreenElement) browser.runtime.sendMessage({ video: true, width: v.videoWidth, height: v.videoHeight });
  }
  document.addEventListener('fullscreenchange', function () {
    var e = document.fullscreenElement;
    if (!e) return;
    var all = e.tagName === 'VIDEO' ? [e] : Array.prototype.slice.call(e.querySelectorAll('video'));
    if (!all.length) return;
    // With several videos (an ad over the film), the biggest on screen counts.
    var v = all.sort(function (a, b) { return b.clientWidth * b.clientHeight - a.clientWidth * a.clientHeight; })[0];
    tell(v);
    if (!v.polarisWatched) { v.polarisWatched = true; v.addEventListener('resize', function () { var f = document.fullscreenElement; if (f && (f === v || f.contains(v))) tell(v); }); }
  }, true);
})();
