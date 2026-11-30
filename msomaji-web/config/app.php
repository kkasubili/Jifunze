<?php
declare(strict_types=1);

if (session_status() === PHP_SESSION_NONE) {
    session_set_cookie_params([
        'lifetime' => 86400 * 7,
        'path' => '/',
        'httponly' => true,
        'samesite' => 'Lax',
    ]);
    session_start();
}

require_once __DIR__ . '/database.php';

define('APP_NAME', 'MSOMAJI');
define('UPLOAD_PDF_DIR', dirname(__DIR__) . '/uploads/pdfs');
define('MAX_UPLOAD_BYTES', 25 * 1024 * 1024); // 25 MB

const EDUCATION_LEVELS = ['Primary', 'Secondary', 'College', 'University'];
const RESOURCE_TYPES = ['PDF Book', 'Scheme of Work', 'Lesson Plan', 'Notes', 'Past Paper'];

function basePath(): string
{
    $scriptDir = str_replace('\\', '/', dirname($_SERVER['SCRIPT_NAME'] ?? '/'));
    if (str_ends_with($scriptDir, '/admin') || str_ends_with($scriptDir, '/api')) {
        $scriptDir = dirname($scriptDir);
    }
    return rtrim($scriptDir, '/');
}

function appUrl(string $path = ''): string
{
    $base = basePath();
    $clean = ltrim($path, '/');
    return ($base === '' ? '' : $base) . '/' . $clean;
}

function e(?string $value): string
{
    return htmlspecialchars($value ?? '', ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function csrfToken(): string
{
    if (empty($_SESSION['csrf_token'])) {
        $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
    }
    return $_SESSION['csrf_token'];
}

function verifyCsrf(?string $token): bool
{
    return is_string($token)
        && isset($_SESSION['csrf_token'])
        && hash_equals($_SESSION['csrf_token'], $token);
}

function currentUser(): ?array
{
    if (empty($_SESSION['user_id'])) {
        return null;
    }
    static $cached = null;
    if ($cached !== null) {
        return $cached;
    }
    $pdo = getDbConnection();
    $stmt = $pdo->prepare('SELECT id, full_name, email, role, institution, is_active FROM users WHERE id = ? LIMIT 1');
    $stmt->execute([(int)$_SESSION['user_id']]);
    $user = $stmt->fetch();
    if (!$user || !(int)$user['is_active']) {
        unset($_SESSION['user_id']);
        return null;
    }
    $cached = $user;
    return $user;
}

function requireLogin(): array
{
    $user = currentUser();
    if (!$user) {
        header('Location: ' . appUrl('login.php'));
        exit;
    }
    return $user;
}

function requireAdmin(): array
{
    $user = requireLogin();
    if ($user['role'] !== 'admin') {
        http_response_code(403);
        echo 'Access denied. Administrator privileges required.';
        exit;
    }
    return $user;
}

function setFlash(string $type, string $message): void
{
    $_SESSION['flash'] = ['type' => $type, 'message' => $message];
}

function consumeFlash(): ?array
{
    if (empty($_SESSION['flash'])) {
        return null;
    }
    $flash = $_SESSION['flash'];
    unset($_SESSION['flash']);
    return $flash;
}

function formatBytes(int $bytes): string
{
    if ($bytes < 1024) {
        return $bytes . ' B';
    }
    $kb = $bytes / 1024;
    if ($kb < 1024) {
        return round($kb) . ' KB';
    }
    return number_format($kb / 1024, 1) . ' MB';
}

function handlePdfUpload(array $file): array
{
    if (($file['error'] ?? UPLOAD_ERR_NO_FILE) !== UPLOAD_ERR_OK) {
        throw new RuntimeException('Please choose a valid PDF file to upload.');
    }
    $size = (int)($file['size'] ?? 0);
    if ($size <= 0 || $size > MAX_UPLOAD_BYTES) {
        throw new RuntimeException('PDF file must be under 25 MB.');
    }
    $tmpPath = $file['tmp_name'] ?? '';
    $handle = fopen($tmpPath, 'rb');
    $magic = $handle ? fread($handle, 5) : '';
    if ($handle) {
        fclose($handle);
    }
    if ($magic !== '%PDF-') {
        throw new RuntimeException('Invalid file format. Only authentic PDF documents are allowed.');
    }

    if (!is_dir(UPLOAD_PDF_DIR)) {
        mkdir(UPLOAD_PDF_DIR, 0755, true);
    }

    $originalName = basename((string)($file['name'] ?? 'document.pdf'));
    $safeBase = preg_replace('/[^a-zA-Z0-9._-]/', '_', $originalName);
    if (!str_ends_with(strtolower($safeBase), '.pdf')) {
        $safeBase .= '.pdf';
    }
    $storedName = time() . '_' . bin2hex(random_bytes(5)) . '_' . $safeBase;
    $targetPath = UPLOAD_PDF_DIR . '/' . $storedName;

    if (!move_uploaded_file($tmpPath, $targetPath)) {
        throw new RuntimeException('Failed to store uploaded PDF file. Check uploads/pdfs folder permissions.');
    }

    return [
        'file_name' => $originalName,
        'stored_name' => $storedName,
        'file_size_bytes' => $size,
    ];
}
