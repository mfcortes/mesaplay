$ErrorActionPreference = "Stop"

$baseUrl = "http://localhost:8080"

Write-Host "1) Health"
$health = Invoke-RestMethod "$baseUrl/health"
Write-Host "Respuesta /health: $health"

Write-Host ""
Write-Host "2) Login para obtener JWT"
$loginPayload = @{
    email = "dev@mesaplay.local"
    password = "dev12345"
    restauranteCodigo = "MUNDOCARTA"
    codigoNoche = "NOCHE123"
} | ConvertTo-Json

try {
    $auth = Invoke-RestMethod -Method Post -Uri "$baseUrl/auth/login" -ContentType "application/json" -Body $loginPayload
}
catch {
    $registerPayload = @{
        nombre = "Dev User"
        email = "dev@mesaplay.local"
        password = "dev12345"
        restauranteCodigo = "MUNDOCARTA"
        codigoNoche = "NOCHE123"
    } | ConvertTo-Json
    $auth = Invoke-RestMethod -Method Post -Uri "$baseUrl/auth/register" -ContentType "application/json" -Body $registerPayload
}

$token = $auth.sessionToken
$headers = @{ Authorization = "Bearer $token" }
Write-Host "JWT obtenido (longitud): $($token.Length)"

Write-Host ""
Write-Host "3) Crear carta"
$payload = @{
    codigo = "CARTA001"
    nombre = "Fuego Inicial"
    descripcionCorta = "Ataque basico de fuego"
    lore = "Carta de prueba"
    tipo = "ATAQUE"
    rareza = "COMUN"
    costo = 1
    imagenUrl = "https://example.com/carta1.png"
    tags = "[`"fuego`",`"inicio`"]"
    stats = "{`"ataque`":10,`"defensa`":2}"
    efectos = "[{`"tipo`":`"dano`",`"valor`":10}]"
    activo = $true
} | ConvertTo-Json -Depth 5

try {
    $created = Invoke-RestMethod -Method Post -Uri "$baseUrl/cartas" -Headers $headers -ContentType "application/json" -Body $payload
    Write-Host "Carta creada con id: $($created.id)"
    $id = $created.id
}
catch {
    Write-Host "No se pudo crear (posible codigo duplicado). Se usara id=1 para prueba de getById."
    $id = 1
}

Write-Host ""
Write-Host "4) Listar cartas"
$list = Invoke-RestMethod -Uri "$baseUrl/cartas" -Headers $headers
$count = @($list).Count
Write-Host "Total cartas: $count"

Write-Host ""
Write-Host "5) Obtener carta por id ($id)"
$byId = Invoke-RestMethod -Uri "$baseUrl/cartas/$id" -Headers $headers
$byId | ConvertTo-Json -Depth 5
