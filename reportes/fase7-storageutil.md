---
title: "Fase 7 — StorageUtil métodos no usados"
date: 2026-06-25
tags: [auditoria, fase7]
---

# Fase 7: Eliminar métodos no referenciados en StorageUtil

## Cambios
Eliminados:
- `getCacheSize(context: Context)` — no referenciado por ningún ViewModel o Worker
- `clearCache(context: Context)` — no referenciado por ningún ViewModel o Worker
- `getDirectorySize(directory: File)` — solo usado por getCacheSize (privado, eliminado en cascada)

Conservados:
- `getClassNotesAIDirectory()` — usado
- `getSubjectDirectory(subjectName: String)` — usado
- `getAudioFile(context: Context, recordingId: Long)` — usado por RecordingViewModel

**Líneas eliminadas: ~14**

## Conexiones
- Proyecto: [[Proyectos/ClassNotes-AI/proyecto CLASSNOTES]]
- Categoría: arreglos
- Relacionados: [[Proyectos/Remember/reportes/_reportes]], [[Proyectos/Remember/connection_log]]
