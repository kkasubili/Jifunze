  </main>

  <nav class="bottom-nav">
    <a href="<?= e(appUrl('index.php')) ?>" class="<?= $currentPage === 'index.php' ? 'active' : '' ?>">Home</a>
    <a href="<?= e(appUrl('browse.php')) ?>" class="<?= $currentPage === 'browse.php' ? 'active' : '' ?>">Library</a>
    <a href="<?= e(appUrl('upload.php')) ?>" class="<?= $currentPage === 'upload.php' ? 'active' : '' ?>">Upload</a>
    <?php if ($user && $user['role'] === 'admin'): ?>
      <a href="<?= e(appUrl('admin/index.php')) ?>">Admin</a>
    <?php endif; ?>
    <a href="<?= e($user ? appUrl('logout.php') : appUrl('login.php')) ?>"><?= $user ? 'Sign Out' : 'Account' ?></a>
  </nav>

  <script src="<?= e(appUrl('assets/js/app.js')) ?>" defer></script>
</body>
</html>
