<?php
require_once __DIR__ . '/config/app.php';
$pdo = getDbConnection();

if (currentUser()) {
    header('Location: index.php');
    exit;
}

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!verifyCsrf($_POST['csrf_token'] ?? null)) {
        setFlash('error', 'Invalid security token.');
        header('Location: register.php');
        exit;
    }

    $fullName = trim($_POST['full_name'] ?? '');
    $email = strtolower(trim($_POST['email'] ?? ''));
    $institution = trim($_POST['institution'] ?? '');
    $role = trim($_POST['role'] ?? 'student');
    $password = (string)($_POST['password'] ?? '');

    if ($fullName === '' || !filter_var($email, FILTER_VALIDATE_EMAIL) || strlen($password) < 6) {
        setFlash('error', 'Enter a valid name, email, and password (at least 6 characters).');
        header('Location: register.php');
        exit;
    }

    $adminCount = (int)$pdo->query("SELECT COUNT(*) FROM users WHERE role = 'admin'")->fetchColumn();
    if ($adminCount === 0) {
        $role = 'admin';
    } elseif (!in_array($role, ['student', 'teacher'], true)) {
        $role = 'student';
    }

    $exists = $pdo->prepare('SELECT id FROM users WHERE LOWER(email) = ? LIMIT 1');
    $exists->execute([$email]);
    if ($exists->fetch()) {
        setFlash('error', 'An account with that email already exists.');
        header('Location: register.php');
        exit;
    }

    $hash = password_hash($password, PASSWORD_DEFAULT);
    $insert = $pdo->prepare('INSERT INTO users (full_name, email, password_hash, role, institution) VALUES (?, ?, ?, ?, ?)');
    $insert->execute([$fullName, $email, $hash, $role, $institution]);

    session_regenerate_id(true);
    $_SESSION['user_id'] = (int)$pdo->lastInsertId();
    setFlash('success', 'Account created! Welcome to MSOMAJI.');
    header('Location: index.php');
    exit;
}

$pageTitle = 'Create Account — MSOMAJI';
require __DIR__ . '/includes/header.php';
?>

<div class="card" style="max-width:480px;margin:20px auto;">
  <h1 style="margin-top:0;">Create MSOMAJI Account</h1>
  <form method="post" action="register.php">
    <input type="hidden" name="csrf_token" value="<?= e(csrfToken()) ?>">
    <div class="form-group">
      <label for="full_name">Full Name *</label>
      <input id="full_name" class="form-control" type="text" name="full_name" required>
    </div>
    <div class="form-group">
      <label for="email">Email Address *</label>
      <input id="email" class="form-control" type="email" name="email" required>
    </div>
    <div class="form-group">
      <label for="institution">School / College / University</label>
      <input id="institution" class="form-control" type="text" name="institution">
    </div>
    <div class="form-group">
      <label for="role">Account Role *</label>
      <select id="role" class="form-control" name="role">
        <option value="student">Student</option>
        <option value="teacher">Teacher / Lecturer</option>
      </select>
    </div>
    <div class="form-group">
      <label for="password">Password (min 6 characters) *</label>
      <input id="password" class="form-control" type="password" name="password" minlength="6" required>
    </div>
    <button type="submit" class="btn btn-green" style="width:100%;">Register</button>
  </form>
  <p style="margin-top:16px;text-align:center;">
    Already have an account? <a href="login.php">Sign In</a>
  </p>
</div>

<?php require __DIR__ . '/includes/footer.php'; ?>
