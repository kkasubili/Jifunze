<?php
require_once __DIR__ . '/config/app.php';
$pdo = getDbConnection();

$id = (int)($_GET['id'] ?? 0);
$stmt = $pdo->prepare('SELECT file_name, stored_name FROM resources WHERE id = ? LIMIT 1');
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

header('Content-Type: application/pdf');
header('Content-Disposition: inline; filename="' . rawurlencode($res['file_name']) . '"');
header('Content-Length: ' . filesize($path));
header('X-Content-Type-Options: nosniff');
readfile($path);
exit;
