document.addEventListener("DOMContentLoaded", renderFooter);

function renderFooter() {
  const footerDiv = document.getElementById("footer");

  footerDiv.innerHTML = `     
        <footer>
            <nav class="footer-nav">
                <ul class="footer-col icon-col">
                <img src="/image/icon.png" height="70" />
                </ul>
                <ul class="footer-col">
                <li class="footer-col-title">Company</li>
                <li>About</li>
                <li>Careers</li>
                <li>Press</li>
                </ul>
                <ul class="footer-col">
                <li class="footer-col-title">Support</li>
                <li>Account</li>
                <li>Help Center</li>
                <li>Contact</li>
                </ul>
                <ul class="footer-col">
                <li class="footer-col-title">Legals</li>
                <li>Terms</li>
                <li>Privacy Policy</li>
                <li>Licensing</li>
                </ul>
            </nav>
        </footer>`;
}
