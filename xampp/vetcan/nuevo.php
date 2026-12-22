<?php
require 'conexion.php';
if (!isset($_SESSION['id'])) { header('Location: login.php'); exit; }

$especies = ['Perro', 'Gato', 'Ave', 'Conejo'];
$atenciones = ['control' => 'Control', 'consulta' => 'Consulta', 'emergencia' => 'Emergencia'];
$error = '';
$mensaje = '';
$codigo = '';
$titulo = '';
$descripcion = '';
$especie = 'Perro';
$atencion = 'consulta';
$historia = false;

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    $titulo = trim($_POST['titulo'] ?? '');
    $descripcion = trim($_POST['descripcion'] ?? '');
    $especie = in_array($_POST['especie'] ?? '', $especies) ? $_POST['especie'] : 'Perro';
    $atencion = isset($atenciones[$_POST['atencion'] ?? '']) ? $_POST['atencion'] : 'consulta';
    $historia = isset($_POST['historia']);

    if (mb_strlen($titulo) < 5) {
        $error = 'El título debe tener al menos 5 caracteres';
    } elseif ($descripcion === '') {
        $error = 'La descripción es obligatoria';
    } else {
        $textoAtencion = $atenciones[$atencion];
        $u = $historia ? 1 : 0;
        $temporal = uniqid('TMP');
        // 1. registrar el paciente
        $sql = $conexion->prepare("INSERT INTO pacientes (codigo, titulo, descripcion, especie, atencion, estado, historia, usuario_id) VALUES (?, ?, ?, ?, ?, 'En espera', ?, ?)");
        $sql->bind_param('sssssii', $temporal, $titulo, $descripcion, $especie, $textoAtencion, $u, $_SESSION['id']);
        $sql->execute();
        $id = $conexion->insert_id;
        // 2. ponerle su código PC-009, PC-010...
        $codigo = sprintf('PC-%03d', $id);
        $sql = $conexion->prepare('UPDATE pacientes SET codigo = ? WHERE id = ?');
        $sql->bind_param('si', $codigo, $id);
        $sql->execute();

        $mensaje = 'Paciente registrado: ' . $titulo . ' (' . $textoAtencion . ($historia ? ' - HISTORIA NUEVA' : '') . ')';
        $titulo = '';
        $descripcion = '';
        $historia = false;
    }
}
?>
<!DOCTYPE html>
<html lang="es">
<head><meta charset="UTF-8"><title>Nuevo paciente - VetCan</title><link rel="stylesheet" href="estilo.css"></head>
<body>
<header><h1>VetCan · Nuevo paciente</h1></header>
<main style="max-width:620px">
    <form class="tarjeta" method="post">
        <h2 id="tituloPagina" style="margin-top:0">Registrar paciente</h2>

        <label for="titulo">Título</label>
        <input type="text" id="titulo" name="titulo" placeholder="Mínimo 5 caracteres" value="<?= e($titulo) ?>">

        <label for="descripcion">Descripción</label>
        <textarea id="descripcion" name="descripcion"><?= e($descripcion) ?></textarea>

        <div class="dos-columnas">
            <div>
                <label for="especie">Especie</label>
                <select id="especie" name="especie">
                    <?php foreach ($especies as $c): ?>
                        <option <?= $especie === $c ? 'selected' : '' ?>><?= $c ?></option>
                    <?php endforeach; ?>
                </select>
            </div>
            <div>
                <label for="atencion">Atención</label>
                <select id="atencion" name="atencion">
                    <?php foreach ($atenciones as $valor => $texto): ?>
                        <option value="<?= $valor ?>" <?= $atencion === $valor ? 'selected' : '' ?>><?= $texto ?></option>
                    <?php endforeach; ?>
                </select>
            </div>
        </div>

        <p class="fila" style="margin-top:34px">
            <input type="checkbox" id="historia" name="historia" <?= $historia ? 'checked' : '' ?>><label for="historia" id="lblHistoria" class="inline">Abrir historia clínica</label>
        </p>

        <p class="fila" style="margin-top:34px">
            <button id="btnGuardar" class="verde" type="submit" disabled>Guardar paciente</button>
            <button id="btnVolver" class="gris" type="button" onclick="location.href='panel.php'">Volver al panel</button>
        </p>
        <p id="error" class="error"><?= e($error) ?></p>
        <?php if ($mensaje): ?>
            <div id="mensaje" class="ok"><?= e($mensaje) ?></div>
            <p id="codigoPaciente" class="estado">Código de paciente: <?= e($codigo) ?></p>
        <?php endif; ?>
    </form>
</main>
<script>
    // El botón Guardar se habilita con 5 o más caracteres en el título
    var titulo = document.getElementById('titulo');
    function revisar() { document.getElementById('btnGuardar').disabled = titulo.value.trim().length < 5; }
    titulo.addEventListener('input', revisar);
    revisar();
</script>
</body>
</html>
