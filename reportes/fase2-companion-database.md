---
title: "Fase 2 — Eliminar Companion Object AppDatabase"
date: 2026-06-25
tags: [auditoria, fase2]
---

# Fase 2: Eliminar Companion Object de AppDatabase

## Cambios

### AppDatabase.kt
- Eliminado `companion object` completo (singleton manual con double-checked locking)
- Eliminados imports: `android.content.Context`, `androidx.room.Room`
- Clase queda como `abstract class` pura con solo `abstract fun subjectProfileDao()` y `abstract fun recordingDao()`

### AppModule.kt
- Cambiado `AppDatabase.getInstance(context)` → `Room.databaseBuilder(...).build()`
- Agregado import: `androidx.room.Room`

## Motivación
Hilt ya provee la instancia via `@Provides @Singleton` en AppModule. El singleton manual dentro de la clase era código muerto: solo 1 call site (AppModule), y Hilt se encarga del ciclo de vida.

**Líneas eliminadas: ~18**

## Conexiones
- Proyecto: [[Proyectos/ClassNotes-AI/proyecto CLASSNOTES]]
- Categoría: arreglos
- Relacionados: [[Proyectos/Remember/reportes/_reportes]], [[Proyectos/Remember/connection_log]]
