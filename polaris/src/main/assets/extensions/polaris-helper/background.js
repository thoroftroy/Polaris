// Hands what the page helper found to Polaris itself.
browser.runtime.onMessage.addListener(function (m) { if (m && m.video) browser.runtime.sendNativeMessage('polaris', m); });
