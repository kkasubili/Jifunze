<?php
require_once __DIR__ . '/config/app.php';
$pdo = getDbConnection();

$q = trim($_GET['q'] ?? '');
$level = trim($_GET['level'] ?? '');
$type = trim($_GET['type'] ?? '');
$subject = trim($_GET['subject'] ?? '');
$classGrade = trim($_GET['class'] ?? '');
$sort = trim($_GET['sort'] ?? 'latest');

$where = [];
$params = [];

if ($q !== '') {
    $where[] = '(r.title LIKE ? OR r.subject LIKE ? OR r.class_grade LIKE ? OR r.description LIKE ?)';
    $like = '%' . $q . '%';
    array_push($params, $like, $like, $like, $like);
}
if ($level !== '') {
    $where[] = 'r.education_level = ?';
    $params[] = $level;
}
if ($type !== '') {
    $where[] = 'r.resource_type = ?';
    $params[] = $type;
}
if ($subject !== '') {
    $where[] = 'r.subject = ?';
    $params[] = $subject;
}
if ($classGrade !== '') {
    $where[] = 'r.class_grade = ?';
    $params[] = $classGrade;
}

$orderBy = match ($sort) {
    'downloads' => 'r.downloads_count DESC, r.created_at DESC',
    'title' => 'r.title ASC',
    default => 'r.created_at DESC',
};

$sql = 'SELECT r.*, u.full_name AS author_name FROM resources r LEFT JOIN users u ON r.uploaded_by = u.id';
if ($where) {
    $sql .= ' WHERE ' . implode(' AND ', $where);
}
$sql .= ' ORDER BY ' . $orderBy;

$stmt = $pdo->prepare($sql);
$stmt->execute($params);
$resources = $stmt->fetchAll();

$subjects = $pdo->query('SELECT DISTINCT subject FROM categories UNION SELECT DISTINCT subject FROM resources ORDER BY subject ASC')->fetchAll(PDO::FETCH_COLUMN);
$classes = $pdo->query('SELECT DISTINCT class_grade FROM categories UNION SELECT DISTINCT class_grade FROM resources ORDER BY class_grade ASC')->fetchAll(PDO::FETCH_COLUMN);

$pageTitle = 'Browse Library — MSOMAJI';
require __DIR__ . '/includes/header.php';
?>

<h1>Search &amp; Filter Library</h1>

<form class="card" method="get" action="browse.php" style="margin-bottom:20px;">
  <div class="grid-4">
    <div class="form-group">
      <label for="q">Keyword</label>
      <input id="q" class="form-control" type="text" name="q" value="<?= e($q) ?>" placeholder="Title, topic, subject…">
    </div>
    <div class="form-group">
      <label for="level">Education Level</label>
      <select id="level" class="form-control" name="level">
        <option value="">All Levels</option>
        <?php foreach (EDUCATION_LEVELS as $lvl): ?>
          <option value="<?= e($lvl) ?>" <?= $level === $lvl ? 'selected' : '' ?>><?= e($lvl) ?></option>
        <?php endforeach; ?>
      </select>
    </div>
    <div class="form-group">
      <label for="type">Resource Type</label>
      <select id="type" class="form-control" name="type">
        <option value="">All Formats</option>
        <?php foreach (RESOURCE_TYPES as $rt): ?>
          <option value="<?= e($rt) ?>" <?= $type === $rt ? 'selected' : '' ?>><?= e($rt) ?></option>
        <?php endforeach; ?>
      </select>
    </div>
    <div class="form-group">
      <label for="subject">Subject</label>
      <select id="subject" class="form-control" name="subject">
        <option value="">All Subjects</option>
        <?php foreach ($subjects as $s): ?>
          <option value="<?= e($s) ?>" <?= $subject === $s ? 'selected' : '' ?>><?= e($s) ?></option>
        <?php endforeach; ?>
      </select>
    </div>
    <div class="form-group">
      <label for="class">Class / Grade</label>
      <select id="class" class="form-control" name="class">
        <option value="">All Classes</option>
        <?php foreach ($classes as $c): ?>
          <option value="<?= e($c) ?>" <?= $classGrade === $c ? 'selected' : '' ?>><?= e($c) ?></option>
        <?php endforeach; ?>
      </select>
    </div>
    <div class="form-group">
      <label for="sort">Sort By</label>
      <select id="sort" class="form-control" name="sort">
        <option value="latest" <?= $sort === 'latest' ? 'selected' : '' ?>>Newest First</option>
        <option value="downloads" <?= $sort === 'downloads' ? 'selected' : '' ?>>Most Downloaded</option>
        <option value="title" <?= $sort === 'title' ? 'selected' : '' ?>>Title (A–Z)</option>
      </select>
    </div>
  </div>
  <div style="display:flex;gap:10px;margin-top:8px;">
    <button type="submit" class="btn btn-primary">Apply Filters</button>
    <a href="browse.php" class="btn btn-outline">Reset</a>
  </div>
</form>

<p style="color:var(--muted);font-weight:600;"><?= count($resources) ?> resources found</p>

<?php if (empty($resources)): ?>
  <div class="card">
    <p>No matching resources found. Try adjusting your filters or <a href="upload.php">upload a new PDF</a>.</p>
  </div>
<?php else: ?>
  <section class="grid-cards">
    <?php foreach ($resources as $res): ?>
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
          By <?= e($res['author_name'] ?? 'MSOMAJI Educator') ?> • <?= (int)$res['downloads_count'] ?> downloads • <?= formatBytes((int)$res['file_size_bytes']) ?>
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
