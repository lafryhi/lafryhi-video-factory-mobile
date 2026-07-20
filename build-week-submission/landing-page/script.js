const DEMO_VIDEO_URL = "https://youtu.be/c2dhoQaE2Ls";

const yearNode = document.getElementById("year");
if (yearNode) {
  yearNode.textContent = new Date().getFullYear();
}

const watchDemoLink = document.querySelector('[data-demo-video-link]');
if (watchDemoLink) {
  watchDemoLink.href = DEMO_VIDEO_URL;
  watchDemoLink.target = "_blank";
  watchDemoLink.rel = "noopener noreferrer";
}
