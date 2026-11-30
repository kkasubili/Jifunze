<?php
require_once __DIR__ . '/config/app.php';
$pdo = getDbConnection();
$user = currentUser();

$id = (int)($_GET['id'] ?? 0);
$stmt = $pdo->prepare('SELECT id, file_name, stored_name FROM resources WHERE id = ? LIMIT 1');
$stmt->execute([$id]);
$res = $stmt->fetch();

if (!$res) {
    http_response_code(404);
    exit('Resource not found.');
}

$path = UPLOAD_PDF_DIR . '/' . basename($res['stored_name']);
if (!is_file($path)) {
    http_response_code(404);
    exit('PDF file missing on server.');
}

// Atomically increment download counter and write download log
$pdo->prepare('UPDATE resources SET downloads_count = downloads_count + 1 WHERE id = ?')->execute([$id]);
$pdo->prepare('INSERT INTO download_logs (resource_id, user_id, ip_address) VALUES (?, ?, ?)')->execute([
    $id,
    $user ? (int)$user['id'] : null,
    substr((string)($_SERVER['REMOTE_ADDR'] ?? ''), 0, 45),
]);

header('Content-Type: application/pdf');
header('Content-Disposition: attachment; filename="' . basename($res['file_name']) . '"');
header('Content-Length: ' . filesize($path));
header('Cache-Control: no-store');
readfile($path);
exit;
