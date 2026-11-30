<?php
declare(strict_types=1);
require_once dirname(__DIR__) . '/config/app.php';

header('Content-Type: application/json; charset=utf-8');

try {
    $pdo = getDbConnection();
    $action = $_GET['action'] ?? 'list';

    if ($action === 'stats') {
        $totals = $pdo->query('SELECT COUNT(*) AS total_resources, COALESCE(SUM(downloads_count), 0) AS total_downloads FROM resources')->fetch();
        echo json_encode([
            'ok' => true,
            'total_resources' => (int)$totals['total_resources'],
            'total_downloads' => (int)$totals['total_downloads'],
        ]);
        exit;
    }

    $stmt = $pdo->query('
        SELECT r.id, r.title, r.description, r.resource_type, r.education_level, r.subject, r.class_grade, r.file_name, r.file_size_bytes, r.downloads_count, r.created_at, u.full_name AS author_name
        FROM resources r
        LEFT JOIN users u ON r.uploaded_by = u.id
        ORDER BY r.created_at DESC
        LIMIT 100
    ');
    echo json_encode([
        'ok' => true,
        'resources' => $stmt->fetchAll(),
    ]);
} catch (Throwable $ex) {
    http_response_code(500);
    echo json_encode([
        'ok' => false,
        'error' => 'Database error: ' . $ex->getMessage(),
    ]);
}
