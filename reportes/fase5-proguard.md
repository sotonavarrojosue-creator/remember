---
title: "Fase 5 — ProGuard Rules Muertas"
date: 2026-06-25
tags: [auditoria, fase5]
---

# Fase 5: Limpiar proguard-rules.pro

## Cambios
Eliminadas las siguientes reglas:
- **Gson** `@SerializedName` — el proyecto usa default Gson, no hay anotaciones custom
- **Hilt** `FragmentContextWrapper` duplicado (línea 46 repetía línea 23)
- **WorkManager** `DelegateWorker` y `ListenableWorker` — no hay implementaciones de estos
- **WorkManager** `Worker` genérico mantenido como `CoroutineWorker` (el que realmente se usa)
- **Room** movido arriba (solo reordenado)

Conservado: Hilt, OkHttp, Coroutines, EncryptedSharedPreferences, Room, CoroutineWorker.

**Líneas eliminadas: ~16**

## Conexiones
- Proyecto: [[Proyectos/ClassNotes-AI/proyecto CLASSNOTES]]
- Categoría: arreglos
- Relacionados: [[Proyectos/Remember/reportes/_reportes]], [[Proyectos/Remember/connection_log]]
