<?php
// API REST de pacientes (para Postman y Newman, sesiones 4 y 5).
//   GET    api/pacientes.php              lista (opcional ?estado=En espera)
//   GET    api/pacientes.php?id=1         un paciente (404 si no existe)
//   POST   api/pacientes.php              crea (JSON: titulo, descripcion, atencion, especie)
//   PUT    api/pacientes.php?id=1         reemplaza titulo, atencion y estado
//   PATCH  api/pacientes.php?id=1         cambia solo el estado
//   DELETE api/pacientes.php?id=1         elimina
// Sin autenticación: es solo para practicar.
define('SIN_SESION', true);
require __DIR__ . '/../conexion.php';
header('Content-Type: application/json; charset=utf-8');

const ATENCIONES = ['Control', 'Consulta', 'Emergencia'];
const ESTADOS = ['En espera', 'En consulta', 'Atendido'];

function responder($http, $datos) {
    http_response_code($http);
    echo json_encode($datos, JSON_UNESCAPED_UNICODE);
    exit;
}

function dar_forma($fila) {
    $fila['id'] = (int)$fila['id'];
    $fila['historia'] = (bool)$fila['historia'];
    return $fila;
}

function buscar_paciente($conexion, $id) {
    $sql = $conexion->prepare('SELECT id, codigo, titulo, descripcion, especie, atencion, estado, historia FROM pacientes WHERE id = ?');
    $sql->bind_param('i', $id);
    $sql->execute();
    $fila = $sql->get_result()->fetch_assoc();
    return $fila ? dar_forma($fila) : null;
}

$metodo = $_SERVER['REQUEST_METHOD'];
$id = (int)($_GET['id'] ?? 0);
$entrada = json_decode(file_get_contents('php://input'), true);
if (!is_array($entrada)) { $entrada = []; }

if ($metodo === 'GET') {
    if ($id) {
        $t = buscar_paciente($conexion, $id);
        if (!$t) { responder(404, ['error' => 'Paciente no encontrado']); }
        responder(200, $t);
    }
    $estado = $_GET['estado'] ?? '';
    if ($estado !== '') {
        $sql = $conexion->prepare('SELECT id, codigo, titulo, descripcion, especie, atencion, estado, historia FROM pacientes WHERE estado = ? ORDER BY id');
        $sql->bind_param('s', $estado);
    } else {
        $sql = $conexion->prepare('SELECT id, codigo, titulo, descripcion, especie, atencion, estado, historia FROM pacientes ORDER BY id');
    }
    $sql->execute();
    $lista = array_map('dar_forma', $sql->get_result()->fetch_all(MYSQLI_ASSOC));
    responder(200, $lista);
}

if ($metodo === 'POST') {
    $titulo = trim($entrada['titulo'] ?? '');
    $descripcion = trim($entrada['descripcion'] ?? '');
    $atencion = $entrada['atencion'] ?? 'Consulta';
    $especie = $entrada['especie'] ?? 'Perro';
    if (mb_strlen($titulo) < 5) { responder(400, ['error' => 'El título debe tener al menos 5 caracteres']); }
    if (!in_array($atencion, ATENCIONES)) { responder(400, ['error' => 'Atencion inválida']); }
    $temporal = uniqid('TMP');
    $usuario = 1;
    $sql = $conexion->prepare("INSERT INTO pacientes (codigo, titulo, descripcion, especie, atencion, estado, usuario_id) VALUES (?, ?, ?, ?, ?, 'En espera', ?)");
    $sql->bind_param('sssssi', $temporal, $titulo, $descripcion, $especie, $atencion, $usuario);
    $sql->execute();
    $nuevo = $conexion->insert_id;
    $codigo = sprintf('PC-%03d', $nuevo);
    $sql = $conexion->prepare('UPDATE pacientes SET codigo = ? WHERE id = ?');
    $sql->bind_param('si', $codigo, $nuevo);
    $sql->execute();
    responder(201, buscar_paciente($conexion, $nuevo));
}

if ($metodo === 'PUT' || $metodo === 'PATCH' || $metodo === 'DELETE') {
    if (!$id || !buscar_paciente($conexion, $id)) { responder(404, ['error' => 'Paciente no encontrado']); }

    if ($metodo === 'DELETE') {
        $sql = $conexion->prepare('DELETE FROM pacientes WHERE id = ?');
        $sql->bind_param('i', $id);
        $sql->execute();
        responder(200, ['eliminado' => true]);
    }

    if ($metodo === 'PUT') {
        $titulo = trim($entrada['titulo'] ?? '');
        $atencion = $entrada['atencion'] ?? '';
        $estado = $entrada['estado'] ?? '';
        if (mb_strlen($titulo) < 5 || !in_array($atencion, ATENCIONES) || !in_array($estado, ESTADOS)) {
            responder(400, ['error' => 'Datos inválidos: titulo, atencion y estado son obligatorios']);
        }
        $sql = $conexion->prepare('UPDATE pacientes SET titulo = ?, atencion = ?, estado = ? WHERE id = ?');
        $sql->bind_param('sssi', $titulo, $atencion, $estado, $id);
        $sql->execute();
    } else { // PATCH: solo el estado
        $estado = $entrada['estado'] ?? '';
        if (!in_array($estado, ESTADOS)) { responder(400, ['error' => 'Estado inválido']); }
        $sql = $conexion->prepare('UPDATE pacientes SET estado = ? WHERE id = ?');
        $sql->bind_param('si', $estado, $id);
        $sql->execute();
    }
    responder(200, buscar_paciente($conexion, $id));
}

responder(405, ['error' => 'Método no permitido']);
