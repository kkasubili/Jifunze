<?php
require_once dirname(__DIR__) . '/config/app.php';
$admin = requireAdmin();
$pdo = getDbConnection();

// Handle Admin POST actions
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!verifyCsrf($_POST['csrf_token'] ?? null)) {
        setFlash('error', 'Invalid CSRF token.');
        header('Location: index.php');
        exit;
    }

    $action = $_POST['action'] ?? '';

    try {
        if ($action === 'upload_resource') {
            $uploaded = handlePdfUpload($_FILES['pdf_file'] ?? []);
            $title = trim($_POST['title'] ?? '');
            $description = trim($_POST['description'] ?? '');
            $type = trim($_POST['resource_type'] ?? 'Notes');
            $level = trim($_POST['education_level'] ?? 'Secondary');
            $subject = trim($_POST['subject'] ?? '');
            $classGrade = trim($_POST['class_grade'] ?? '');

            $pdo->prepare('INSERT IGNORE INTO categories (education_level, subject, class_grade) VALUES (?, ?, ?)')->execute([$level, $subject, $classGrade]);
            $catStmt = $pdo->prepare('SELECT id FROM categories WHERE education_level = ? AND subject = ? AND class_grade = ?');
            $catStmt->execute([$level, $subject, $classGrade]);
            $catId = $catStmt->fetchColumn() ?: null;

            $pdo->prepare('
                INSERT INTO resources (title, description, resource_type, education_level, category_id, subject, class_grade, file_name, stored_name, file_size_bytes, uploaded_by)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            ')->execute([$title, $description, $type, $level, $catId, $subject, $classGrade, $uploaded['file_name'], $uploaded['stored_name'], $uploaded['file_size_bytes'], (int)$admin['id']]);
            setFlash('success', 'Uploaded resource "' . $title . '".');
        } elseif ($action === 'edit_resource') {
            $id = (int)($_POST['resource_id'] ?? 0);
            $pdo->prepare('UPDATE resources SET title = ?, description = ?, resource_type = ?, education_level = ?, subject = ?, class_grade = ? WHERE id = ?')
                ->execute([
                    trim($_POST['title'] ?? ''),
                    trim($_POST['description'] ?? ''),
                    trim($_POST['resource_type'] ?? 'Notes'),
                    trim($_POST['education_level'] ?? 'Secondary'),
                    trim($_POST['subject'] ?? ''),
                    trim($_POST['class_grade'] ?? ''),
                    $id
                ]);
            setFlash('success', 'Resource updated.');
        } elseif ($action === 'delete_resource') {
            $id = (int)($_POST['resource_id'] ?? 0);
            $stmt = $pdo->prepare('SELECT stored_name FROM resources WHERE id = ?');
            $stmt->execute([$id]);
            $stored = $stmt->fetchColumn();
            if ($stored) {
                $path = UPLOAD_PDF_DIR . '/' . basename($stored);
                if (is_file($path)) {
                    unlink($path);
                }
            }
            $pdo->prepare('DELETE FROM resources WHERE id = ?')->execute([$id]);
            setFlash('success', 'Resource deleted.');
        } elseif ($action === 'add_category') {
            $pdo->prepare('INSERT IGNORE INTO categories (education_level, subject, class_grade, description) VALUES (?, ?, ?, ?)')
                ->execute([
                    trim($_POST['education_level'] ?? 'Secondary'),
                    trim($_POST['subject'] ?? ''),
                    trim($_POST['class_grade'] ?? ''),
                    trim($_POST['description'] ?? '')
                ]);
            setFlash('success', 'Category saved.');
        } elseif ($action === 'delete_category') {
            $pdo->prepare('DELETE FROM categories WHERE id = ?')->execute([(int)($_POST['category_id'] ?? 0)]);
            setFlash('success', 'Category deleted.');
        } elseif ($action === 'update_user') {
            $uid = (int)($_POST['user_id'] ?? 0);
            if ($uid === (int)$admin['id']) {
                setFlash('error', 'You cannot modify your own active admin status.');
            } else {
                $role = in_array($_POST['role'] ?? '', ['student', 'teacher', 'admin'], true) ? $_POST['role'] : 'student';
                $active = isset($_POST['is_active']) ? 1 : 0;
                $pdo->prepare('UPDATE users SET role = ?, is_active = ? WHERE id = ?')->execute([$role, $active, $uid]);
                setFlash('success', 'User updated.');
            }
        } elseif ($action === 'delete_user') {
            $uid = (int)($_POST['user_id'] ?? 0);
            if ($uid !== (int)$admin['id']) {
                $pdo->prepare('DELETE FROM users WHERE id = ?')->execute([$uid]);
                setFlash('success', 'User deleted.');
            }
        }
    } catch (Throwable $ex) {
        setFlash('error', $ex->getMessage());
    }

    header('Location: index.php');
    exit;
}

$totals = $pdo->query('SELECT COUNT(*) AS files, COALESCE(SUM(downloads_count),0) AS downloads FROM resources')->fetch();
$totalUsers = (int)$pdo->query('SELECT COUNT(*) FROM users')->fetchColumn();
$totalCats = (int)$pdo->query('SELECT COUNT(*) FROM categories')->fetchColumn();

$resources = $pdo->query('SELECT r.*, u.full_name AS author_name FROM resources r LEFT JOIN users u ON r.uploaded_by = u.id ORDER BY r.created_at DESC')->fetchAll();
$users = $pdo->query('SELECT id, full_name, email, role, institution, is_active, created_at FROM users ORDER BY created_at DESC')->fetchAll();
$categories = $pdo->query('SELECT * FROM categories ORDER BY education_level, subject, class_grade')->fetchAll();
$levelStats = $pdo->query('SELECT education_level, COUNT(*) AS cnt, COALESCE(SUM(downloads_count),0) AS dl FROM resources GROUP BY education_level')->fetchAll();

$pageTitle = 'Admin Dashboard — MSOMAJI';
require dirname(__DIR__) . '/includes/header.php';
?>

<h1>MSOMAJI Admin Dashboard</h1>

<section class="grid-4" style="margin-bottom:20px;">
  <div class="card"><div style="color:var(--muted);">Resources</div><div style="font-size:1.8rem;font-weight:800;color:var(--blue);"><?= (int)$totals['files'] ?></div></div>
  <div class="card"><div style="color:var(--muted);">Total Downloads</div><div style="font-size:1.8rem;font-weight:800;color:var(--green);"><?= (int)$totals['downloads'] ?></div></div>
  <div class="card"><div style="color:var(--muted);">Registered Users</div><div style="font-size:1.8rem;font-weight:800;color:var(--blue);"><?= $totalUsers ?></div></div>
  <div class="card"><div style="color:var(--muted);">Categories</div><div style="font-size:1.8rem;font-weight:800;color:var(--green);"><?= $totalCats ?></div></div>
</section>

<!-- Download Statistics by Education Level -->
<section class="card" style="margin-bottom:20px;">
  <h2 style="margin-top:0;">Download Statistics by Level</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Education Level</th><th>Resources</th><th>Downloads</th></tr></thead>
      <tbody>
        <?php foreach ($levelStats as $row): ?>
          <tr>
            <td><strong><?= e($row['education_level']) ?></strong></td>
            <td><?= (int)$row['cnt'] ?></td>
            <td><span class="pill pill-green"><?= (int)$row['dl'] ?> downloads</span></td>
          </tr>
        <?php endforeach; ?>
      </tbody>
    </table>
  </div>
</section>

<!-- Quick Upload Without Coding -->
<section class="card" style="margin-bottom:20px;">
  <h2 style="margin-top:0;">Quick Upload Resource</h2>
  <form method="post" enctype="multipart/form-data">
    <input type="hidden" name="csrf_token" value="<?= e(csrfToken()) ?>">
    <input type="hidden" name="action" value="upload_resource">
    <div class="grid-4">
      <div class="form-group">
        <label>PDF File *</label>
        <input class="form-control" type="file" name="pdf_file" accept="application/pdf,.pdf" required>
      </div>
      <div class="form-group">
        <label>Title *</label>
        <input class="form-control" type="text" name="title" required>
      </div>
      <div class="form-group">
        <label>Type *</label>
        <select class="form-control" name="resource_type">
          <?php foreach (RESOURCE_TYPES as $rt): ?><option value="<?= e($rt) ?>"><?= e($rt) ?></option><?php endforeach; ?>
        </select>
      </div>
      <div class="form-group">
        <label>Level *</label>
        <select class="form-control" name="education_level">
          <?php foreach (EDUCATION_LEVELS as $lvl): ?><option value="<?= e($lvl) ?>"><?= e($lvl) ?></option><?php endforeach; ?>
        </select>
      </div>
      <div class="form-group">
        <label>Subject *</label>
        <input class="form-control" type="text" name="subject" required>
      </div>
      <div class="form-group">
        <label>Class / Grade *</label>
        <input class="form-control" type="text" name="class_grade" required>
      </div>
    </div>
    <div class="form-group">
      <label>Description</label>
      <textarea class="form-control" name="description" rows="2"></textarea>
    </div>
    <button type="submit" class="btn btn-green">Upload Resource</button>
  </form>
</section>

<!-- Manage Resources -->
<section class="card" style="margin-bottom:20px;">
  <h2 style="margin-top:0;">Manage Resources (Edit / Delete)</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Title</th><th>Level / Type</th><th>Subject &amp; Class</th><th>Downloads</th><th>Actions</th></tr></thead>
      <tbody>
        <?php foreach ($resources as $r): ?>
          <tr>
            <td>
              <form method="post" style="display:grid;gap:6px;">
                <input type="hidden" name="csrf_token" value="<?= e(csrfToken()) ?>">
                <input type="hidden" name="action" value="edit_resource">
                <input type="hidden" name="resource_id" value="<?= (int)$r['id'] ?>">
                <input class="form-control" type="text" name="title" value="<?= e($r['title']) ?>">
                <input class="form-control" type="text" name="description" value="<?= e($r['description']) ?>">
            </td>
            <td>
                <select class="form-control" name="education_level" style="margin-bottom:6px;">
                  <?php foreach (EDUCATION_LEVELS as $lvl): ?>
                    <option value="<?= e($lvl) ?>" <?= $r['education_level'] === $lvl ? 'selected' : '' ?>><?= e($lvl) ?></option>
                  <?php endforeach; ?>
                </select>
                <select class="form-control" name="resource_type">
                  <?php foreach (RESOURCE_TYPES as $rt): ?>
                    <option value="<?= e($rt) ?>" <?= $r['resource_type'] === $rt ? 'selected' : '' ?>><?= e($rt) ?></option>
                  <?php endforeach; ?>
                </select>
            </td>
            <td>
                <input class="form-control" type="text" name="subject" value="<?= e($r['subject']) ?>" style="margin-bottom:6px;">
                <input class="form-control" type="text" name="class_grade" value="<?= e($r['class_grade']) ?>">
            </td>
            <td><strong><?= (int)$r['downloads_count'] ?></strong></td>
            <td>
                <button type="submit" class="btn btn-primary" style="margin-bottom:6px;">Save</button>
              </form>
              <form method="post" onsubmit="return confirm('Delete this resource?');">
                <input type="hidden" name="csrf_token" value="<?= e(csrfToken()) ?>">
                <input type="hidden" name="action" value="delete_resource">
                <input type="hidden" name="resource_id" value="<?= (int)$r['id'] ?>">
                <button type="submit" class="btn btn-danger">Delete</button>
              </form>
            </td>
          </tr>
        <?php endforeach; ?>
      </tbody>
    </table>
  </div>
</section>

<!-- Manage Categories -->
<section class="card" style="margin-bottom:20px;">
  <h2 style="margin-top:0;">Manage Categories</h2>
  <form method="post" class="grid-4" style="margin-bottom:14px;">
    <input type="hidden" name="csrf_token" value="<?= e(csrfToken()) ?>">
    <input type="hidden" name="action" value="add_category">
    <select class="form-control" name="education_level">
      <?php foreach (EDUCATION_LEVELS as $lvl): ?><option value="<?= e($lvl) ?>"><?= e($lvl) ?></option><?php endforeach; ?>
    </select>
    <input class="form-control" type="text" name="subject" placeholder="Subject" required>
    <input class="form-control" type="text" name="class_grade" placeholder="Class / Grade" required>
    <button type="submit" class="btn btn-primary">Add Category</button>
  </form>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Level</th><th>Subject</th><th>Class / Grade</th><th>Action</th></tr></thead>
      <tbody>
        <?php foreach ($categories as $c): ?>
          <tr>
            <td><?= e($c['education_level']) ?></td>
            <td><?= e($c['subject']) ?></td>
            <td><?= e($c['class_grade']) ?></td>
            <td>
              <form method="post">
                <input type="hidden" name="csrf_token" value="<?= e(csrfToken()) ?>">
                <input type="hidden" name="action" value="delete_category">
                <input type="hidden" name="category_id" value="<?= (int)$c['id'] ?>">
                <button type="submit" class="btn btn-danger">Delete</button>
              </form>
            </td>
          </tr>
        <?php endforeach; ?>
      </tbody>
    </table>
  </div>
</section>

<!-- Manage Users -->
<section class="card">
  <h2 style="margin-top:0;">Manage Users</h2>
  <div class="table-wrap">
    <table>
      <thead><tr><th>Name</th><th>Email</th><th>Role &amp; Status</th><th>Delete</th></tr></thead>
      <tbody>
        <?php foreach ($users as $u): ?>
          <tr>
            <td><?= e($u['full_name']) ?><br><small style="color:var(--muted);"><?= e($u['institution']) ?></small></td>
            <td><?= e($u['email']) ?></td>
            <td>
              <form method="post" style="display:flex;gap:8px;align-items:center;flex-wrap:wrap;">
                <input type="hidden" name="csrf_token" value="<?= e(csrfToken()) ?>">
                <input type="hidden" name="action" value="update_user">
                <input type="hidden" name="user_id" value="<?= (int)$u['id'] ?>">
                <select class="form-control" name="role" style="width:auto;">
                  <option value="student" <?= $u['role'] === 'student' ? 'selected' : '' ?>>Student</option>
                  <option value="teacher" <?= $u['role'] === 'teacher' ? 'selected' : '' ?>>Teacher</option>
                  <option value="admin" <?= $u['role'] === 'admin' ? 'selected' : '' ?>>Admin</option>
                </select>
                <label style="display:flex;align-items:center;gap:4px;">
                  <input type="checkbox" name="is_active" <?= (int)$u['is_active'] ? 'checked' : '' ?>> Active
                </label>
                <button type="submit" class="btn btn-primary" <?= (int)$u['id'] === (int)$admin['id'] ? 'disabled' : '' ?>>Update</button>
              </form>
            </td>
            <td>
              <?php if ((int)$u['id'] !== (int)$admin['id']): ?>
                <form method="post" onsubmit="return confirm('Remove this user?');">
                  <input type="hidden" name="csrf_token" value="<?= e(csrfToken()) ?>">
                  <input type="hidden" name="action" value="delete_user">
                  <input type="hidden" name="user_id" value="<?= (int)$u['id'] ?>">
                  <button type="submit" class="btn btn-danger">Delete</button>
                </form>
              <?php endif; ?>
            </td>
          </tr>
        <?php endforeach; ?>
      </tbody>
    </table>
  </div>
</section>

<?php require dirname(__DIR__) . '/includes/footer.php'; ?>
