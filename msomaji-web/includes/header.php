<?php
$user = currentUser();
$flash = consumeFlash();
$currentPage = basename($_SERVER['SCRIPT_NAME'] ?? 'index.php');
?>
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <meta name="theme-color" content="#0D5BD9">
  <title><?= e($pageTitle ?? 'MSOMAJI Educational Library') ?></title>
  <link rel="manifest" href="<?= e(appUrl('manifest.webmanifest')) ?>">
  <link rel="icon" href="<?= e(appUrl('assets/icons/icon.svg')) ?>" type="image/svg+xml">
  <link rel="stylesheet" href="<?= e(appUrl('assets/css/style.css')) ?>">
</head>
<body>
  <header class="topbar">
    <div class="topbar-inner">
      <a class="brand" href="<?= e(appUrl('index.php')) ?>">
        <span class="brand-badge">M</span>
        <span>MSOMAJI</span>
      </a>
      <nav class="nav-links">
        <a href="<?= e(appUrl('index.php')) ?>" class="<?= $currentPage === 'index.php' ? 'active' : '' ?>">Home</a>
        <a href="<?= e(appUrl('browse.php')) ?>" class="<?= $currentPage === 'browse.php' ? 'active' : '' ?>">Library</a>
        <a href="<?= e(appUrl('upload.php')) ?>" class="<?= $currentPage === 'upload.php' ? 'active' : '' ?>">Upload</a>
        <?php if ($user && $user['role'] === 'admin'): ?>
          <a href="<?= e(appUrl('admin/index.php')) ?>">Admin</a>
        <?php endif; ?>
        <?php if ($user): ?>
          <a href="<?= e(appUrl('logout.php')) ?>">Sign Out (<?= e($user['full_name']) ?>)</a>
        <?php else: ?>
          <a href="<?= e(appUrl('login.php')) ?>" class="<?= $currentPage === 'login.php' ? 'active' : '' ?>">Sign In</a>
        <?php endif; ?>
      </nav>
    </div>
  </header>

  <main class="container">
    <div id="pwa-install-banner">
      <span><strong>Install MSOMAJI</strong> for fast mobile access and offline shell support.</span>
      <button type="button" id="pwa-install-btn" class="btn btn-green">Install App</button>
    </div>

    <?php if ($flash): ?>
      <div class="flash <?= $flash['type'] === 'error' ? 'flash-error' : 'flash-success' ?>">
        <?= e($flash['message']) ?>
      </div>
    <?php endif; ?>
