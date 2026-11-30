<?php
require_once __DIR__ . '/config/app.php';
$user = requireLogin();
$pdo = getDbConnection();

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!verifyCsrf($_POST['csrf_token'] ?? null)) {
        setFlash('error', 'Invalid security token. Please try again.');
        header('Location: upload.php');
        exit;
    }

    $title = trim($_POST['title'] ?? '');
    $description = trim($_POST['description'] ?? '');
    $resourceType = trim($_POST['resource_type'] ?? '');
    $educationLevel = trim($_POST['education_level'] ?? '');
    $subject = trim($_POST['subject'] ?? '');
    $classGrade = trim($_POST['class_grade'] ?? '');

    if ($title === '' || $subject === '' || $classGrade === '' ||
        !in_array($resourceType, RESOURCE_TYPES, true) ||
        !in_array($educationLevel, EDUCATION_LEVELS, true)) {
        setFlash('error', 'Please fill in all required fields.');
        header('Location: upload.php');
        exit;
    }

    try {
        $uploaded = handlePdfUpload($_FILES['pdf_file'] ?? []);

        // Ensure category exists and get its ID
        $catStmt = $pdo->prepare('INSERT IGNORE INTO categories (education_level, subject, class_grade, description) VALUES (?, ?, ?, ?)');
        $catStmt->execute([$educationLevel, $subject, $classGrade, "$educationLevel - $subject"]);

        $findCat = $pdo->prepare('SELECT id FROM categories WHERE education_level = ? AND subject = ? AND class_grade = ? LIMIT 1');
        $findCat->execute([$educationLevel, $subject, $classGrade]);
        $categoryId = $findCat->fetchColumn() ?: null;

        $insert = $pdo->prepare('
            INSERT INTO resources (title, description, resource_type, education_level, category_id, subject, class_grade, file_name, stored_name, file_size_bytes, uploaded_by)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        ');
        $insert->execute([
            $title,
            $description !== '' ? $description : "$resourceType for $subject ($classGrade)",
            $resourceType,
            $educationLevel,
            $categoryId,
            $subject,
            $classGrade,
            $uploaded['file_name'],
            $uploaded['stored_name'],
            $uploaded['file_size_bytes'],
            (int)$user['id']
        ]);

        $newId = (int)$pdo->lastInsertId();
        setFlash('success', 'Resource published successfully!');
        header('Location: preview.php?id=' . $newId);
        exit;
    } catch (Throwable $ex) {
        setFlash('error', $ex->getMessage());
        header('Location: upload.php');
        exit;
    }
}

$pageTitle = 'Upload PDF Resource — MSOMAJI';
require __DIR__ . '/includes/header.php';
?>

<h1>Upload Educational Resource</h1>

<form class="card" method="post" enctype="multipart/form-data" style="max-width:720px;">
  <input type="hidden" name="csrf_token" value="<?= e(csrfToken()) ?>">

  <div class="form-group">
    <label for="pdf_file">Select PDF File (max 25 MB) *</label>
    <input id="pdf_file" class="form-control" type="file" name="pdf_file" accept="application/pdf,.pdf" required>
  </div>

  <div class="grid-4">
    <div class="form-group">
      <label for="resource_type">Resource Type *</label>
      <select id="resource_type" class="form-control" name="resource_type" required>
        <?php foreach (RESOURCE_TYPES as $rt): ?>
          <option value="<?= e($rt) ?>"><?= e($rt) ?></option>
        <?php endforeach; ?>
      </select>
    </div>
    <div class="form-group">
      <label for="education_level">Education Level *</label>
      <select id="education_level" class="form-control" name="education_level" required>
        <?php foreach (EDUCATION_LEVELS as $lvl): ?>
          <option value="<?= e($lvl) ?>"><?= e($lvl) ?></option>
        <?php endforeach; ?>
      </select>
    </div>
  </div>

  <div class="form-group">
    <label for="title">Resource Title *</label>
    <input id="title" class="form-control" type="text" name="title" placeholder="e.g. Form 4 Physics Paper 2 Revision" required>
  </div>

  <div class="grid-4">
    <div class="form-group">
      <label for="subject">Subject *</label>
      <input id="subject" class="form-control" type="text" name="subject" placeholder="e.g. Mathematics, Biology" required>
    </div>
    <div class="form-group">
      <label for="class_grade">Class / Grade / Year *</label>
      <input id="class_grade" class="form-control" type="text" name="class_grade" placeholder="e.g. Grade 6, Form 4, Year 2" required>
    </div>
  </div>

  <div class="form-group">
    <label for="description">Description</label>
    <textarea id="description" class="form-control" name="description" rows="4" placeholder="Topics covered, term, syllabus year…"></textarea>
  </div>

  <button type="submit" class="btn btn-green">Publish Resource</button>
</form>

<?php require __DIR__ . '/includes/footer.php'; ?>
