<?php
require_once __DIR__ . '/config/app.php';
$pdo = getDbConnection();

$id = (int)($_GET['id'] ?? 0);
$stmt = $pdo->prepare('SELECT r.*, u.full_name AS author_name FROM resources r LEFT JOIN users u ON r.uploaded_by = u.id WHERE r.id = ? LIMIT 1');
$stmt->execute([$id]);
$resource = $stmt->fetch();

if (!$resource) {
    http_response_code(404);
    $pageTitle = 'Resource Not Found — MSOMAJI';
    require __DIR__ . '/includes/header.php';
    echo '<div class="card"><h2>Resource not found</h2><a class="btn btn-primary" href="browse.php">Back to Library</a></div>';
    require __DIR__ . '/includes/footer.php';
    exit;
}

$pageTitle = $resource['title'] . ' — MSOMAJI';
require __DIR__ . '/includes/header.php';
?>

<div class="card" style="margin-bottom:16px;">
  <div style="display:flex;gap:8px;flex-wrap:wrap;margin-bottom:8px;">
    <span class="pill pill-blue"><?= e($resource['education_level']) ?></span>
    <span class="pill pill-green"><?= e($resource['resource_type']) ?></span>
    <span class="pill pill-blue"><?= e($resource['subject']) ?> (<?= e($resource['class_grade']) ?>)</span>
  </div>
  <h1 style="margin:6px 0 8px;"><?= e($resource['title']) ?></h1>
  <p style="color:var(--muted);"><?= nl2br(e($resource['description'])) ?></p>
  <div style="font-size:0.9rem;color:var(--muted);margin-bottom:14px;">
    Uploaded by <strong><?= e($resource['author_name'] ?? 'MSOMAJI Educator') ?></strong>
    • <?= (int)$resource['downloads_count'] ?> downloads
    • <?= formatBytes((int)$resource['file_size_bytes']) ?>
  </div>
  <div style="display:flex;gap:10px;flex-wrap:wrap;">
    <a class="btn btn-green" href="download.php?id=<?= (int)$resource['id'] ?>">Download PDF</a>
    <a class="btn btn-outline" target="_blank" rel="noopener" href="stream_pdf.php?id=<?= (int)$resource['id'] ?>">Open Fullscreen</a>
    <a class="btn btn-soft" href="browse.php">Back to Library</a>
  </div>
</div>

<div class="card">
  <h3 style="margin-top:0;">PDF Preview</h3>
  <iframe class="pdf-frame" src="stream_pdf.php?id=<?= (int)$resource['id'] ?>#toolbar=1" title="<?= e($resource['title']) ?>"></iframe>
</div>

<?php require __DIR__ . '/includes/footer.php'; ?>
