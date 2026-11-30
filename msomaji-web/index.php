<?php
require_once __DIR__ . '/config/app.php';
$pdo = getDbConnection();

$stats = $pdo->query('SELECT COUNT(*) AS total_files, COALESCE(SUM(downloads_count), 0) AS total_downloads FROM resources')->fetch();
$levelsData = $pdo->query('SELECT education_level, COUNT(*) AS cnt FROM resources GROUP BY education_level')->fetchAll();
$levelCounts = [];
foreach ($levelsData as $row) {
    $levelCounts[$row['education_level']] = (int)$row['cnt'];
}

$recentResources = $pdo->query('
    SELECT r.*, u.full_name AS author_name
    FROM resources r
    LEFT JOIN users u ON r.uploaded_by = u.id
    ORDER BY r.downloads_count DESC, r.created_at DESC
    LIMIT 6
')->fetchAll();

$pageTitle = 'MSOMAJI — Educational Resource Platform';
require __DIR__ . '/includes/header.php';
?>

<section class="hero">
  <span class="pill pill-green">OPEN EDUCATIONAL LIBRARY</span>
  <h1>Read, Teach &amp; Excel Together</h1>
  <p>Upload, search, preview, and download PDF books, schemes of work, lesson plans, study notes, and past examination papers across Primary, Secondary, College, and University.</p>
  <form class="search-bar" action="browse.php" method="get">
    <input type="text" name="q" placeholder="Search books, notes, past papers, subjects…">
    <button type="submit" class="btn btn-primary">Search</button>
  </form>
</section>

<section class="grid-4" style="margin-bottom:22px;">
  <div class="card">
    <div style="color:var(--muted);font-size:0.85rem;">Total Resources</div>
    <div style="font-size:1.8rem;font-weight:800;color:var(--blue);"><?= (int)$stats['total_files'] ?></div>
  </div>
  <div class="card">
    <div style="color:var(--muted);font-size:0.85rem;">Total Downloads</div>
    <div style="font-size:1.8rem;font-weight:800;color:var(--green);"><?= (int)$stats['total_downloads'] ?></div>
  </div>
  <div class="card">
    <div style="color:var(--muted);font-size:0.85rem;">Education Levels</div>
    <div style="font-size:1.8rem;font-weight:800;color:var(--blue);">4</div>
  </div>
  <div class="card">
    <div style="color:var(--muted);font-size:0.85rem;">Formats Supported</div>
    <div style="font-size:1.8rem;font-weight:800;color:var(--green);">5 Types</div>
  </div>
</section>

<h2>Browse by Education Level</h2>
<section class="grid-4" style="margin-bottom:24px;">
  <?php foreach (EDUCATION_LEVELS as $lvl): ?>
    <a class="card" href="browse.php?level=<?= urlencode($lvl) ?>">
      <span class="pill pill-blue"><?= $levelCounts[$lvl] ?? 0 ?> PDFs</span>
      <h3 style="margin:10px 0 4px;color:var(--ink);"><?= e($lvl) ?></h3>
      <div style="color:var(--muted);font-size:0.88rem;">Explore <?= e($lvl) ?> books, notes &amp; exams</div>
    </a>
  <?php endforeach; ?>
</section>

<h2>Resource Formats</h2>
<div style="display:flex;flex-wrap:wrap;gap:10px;margin-bottom:24px;">
  <?php foreach (RESOURCE_TYPES as $rtype): ?>
    <a class="btn btn-soft" href="browse.php?type=<?= urlencode($rtype) ?>"><?= e($rtype) ?></a>
  <?php endforeach; ?>
</div>

<div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
  <h2 style="margin:0;">Popular Educational Resources</h2>
  <a href="browse.php" class="btn btn-outline">View All</a>
</div>

<?php if (empty($recentResources)): ?>
  <div class="card">
    <p>No resources uploaded yet. <a href="upload.php">Upload the first PDF resource</a>.</p>
  </div>
<?php else: ?>
  <section class="grid-cards">
    <?php foreach ($recentResources as $res): ?>
      <article class="card">
        <div style="display:flex;gap:8px;flex-wrap:wrap;margin-bottom:8px;">
          <span class="pill pill-blue"><?= e($res['education_level']) ?></span>
          <span class="pill pill-green"><?= e($res['resource_type']) ?></span>
        </div>
        <h3 style="margin:6px 0;"><?= e($res['title']) ?></h3>
        <div style="color:var(--blue);font-weight:600;font-size:0.9rem;margin-bottom:6px;">
          <?= e($res['subject']) ?> • <?= e($res['class_grade']) ?>
        </div>
        <p style="color:var(--muted);font-size:0.9rem;margin:0 0 12px;">
          <?= e(mb_strimwidth($res['description'], 0, 120, '…')) ?>
        </p>
        <div style="font-size:0.82rem;color:var(--muted);margin-bottom:12px;">
          <?= (int)$res['downloads_count'] ?> downloads • <?= formatBytes((int)$res['file_size_bytes']) ?>
        </div>
        <div style="display:flex;gap:8px;">
          <a class="btn btn-outline" style="flex:1;" href="preview.php?id=<?= (int)$res['id'] ?>">Preview PDF</a>
          <a class="btn btn-green" style="flex:1;" href="download.php?id=<?= (int)$res['id'] ?>">Download</a>
        </div>
      </article>
    <?php endforeach; ?>
  </section>
<?php endif; ?>

<?php require __DIR__ . '/includes/footer.php'; ?>
