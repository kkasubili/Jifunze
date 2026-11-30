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
        header('Location: login.php');
        exit;
    }

    $email = strtolower(trim($_POST['email'] ?? ''));
    $password = (string)($_POST['password'] ?? '');

    $stmt = $pdo->prepare('SELECT * FROM users WHERE LOWER(email) = ? LIMIT 1');
    $stmt->execute([$email]);
    $user = $stmt->fetch();

    if (!$user || !password_verify($password, $user['password_hash'])) {
        setFlash('error', 'Invalid email or password.');
        header('Location: login.php');
        exit;
    }

    if (!(int)$user['is_active']) {
        setFlash('error', 'Your account has been suspended by an administrator.');
        header('Location: login.php');
        exit;
    }

    session_regenerate_id(true);
    $_SESSION['user_id'] = (int)$user['id'];
    setFlash('success', 'Welcome back, ' . $user['full_name'] . '!');
    header('Location: ' . ($user['role'] === 'admin' ? 'admin/index.php' : 'index.php'));
    exit;
}

$pageTitle = 'Sign In — MSOMAJI';
require __DIR__ . '/includes/header.php';
?>

<div class="card" style="max-width:460px;margin:20px auto;">
  <h1 style="margin-top:0;">Sign In to MSOMAJI</h1>
  <form method="post" action="login.php">
    <input type="hidden" name="csrf_token" value="<?= e(csrfToken()) ?>">
    <div class="form-group">
      <label for="email">Email Address</label>
      <input id="email" class="form-control" type="email" name="email" required>
    </div>
    <div class="form-group">
      <label for="password">Password</label>
      <input id="password" class="form-control" type="password" name="password" required>
    </div>
    <button type="submit" class="btn btn-primary" style="width:100%;">Sign In</button>
  </form>
  <p style="margin-top:16px;text-align:center;">
    New to MSOMAJI? <a href="register.php">Create an account</a>
  </p>
</div>

<?php require __DIR__ . '/includes/footer.php'; ?>
