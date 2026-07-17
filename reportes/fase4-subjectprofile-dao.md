---
title: "Fase 4 — Duplicado en SubjectProfileDao"
date: 2026-06-25
tags: [auditoria, fase4]
---

# Fase 4: Eliminar método duplicado en SubjectProfileDao

## Cambios
- Eliminado `deleteProfile(profile: SubjectProfile)` (anotación `@Delete`)
- Eliminado import: `androidx.room.Delete`
- Eliminado import: `com.classnotes.ai.data.local.entity.SubjectProfile` (ya no se necesita para el parámetro)

Se conserva `deleteProfileById(id: Long)` que hace exactamente lo mismo.

## Motivación
Dos métodos hacían DELETE de un profile. El que recibe objeto es syntactic sugar para el que recibe ID. Mantener uno solo reduce superficie de testing.

**Líneas eliminadas: ~5**

## Conexiones
- Proyecto: [[Proyectos/ClassNotes-AI/proyecto CLASSNOTES]]
- Categoría: arreglos
- Relacionados: [[Proyectos/Remember/reportes/_reportes]], [[Proyectos/Remember/connection_log]]
