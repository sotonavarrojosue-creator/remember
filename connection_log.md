---
title: "Connection Log"
date: 2026-06-25
tags: [log, auditoria]
---

# Connection Log

## 2026-06-25 — rescrip.py: index automático

- Agregado `generate_index()` a rescrip.py: crea `_resumenes.md` con todos los wikilinks
- Flag `--no-index` para desactivarlo
- Actualizado `Proyectos/Rescrip/_proyecto.md`

## 2026-06-25 — Proyectos como islas + naming fix

- Renombrado `Remember/REMEMBER.md` → `Remember/_proyecto.md` (consistencia)
- Eliminados todos los wikilinks cruzados entre proyectos (ClassNotes-AI ↔ Remember, etc.)
- Solo `INDEX.md` y `VARIOS.md` linkean a proyectos; ningún proyecto linkea a otro
- Quitados de `proyecto CLASSNOTES.md` los links a Remember/connection_log y Remember/reportes/
- Quitados de `Remember/_proyecto.md` los links a Proyectos/ClassNotes-AI/ y Proyectos/_proyectos
- Quitados de `_proyecto.md` los links a VARIOS (TelegramAssistant, Rescrip, ClassNotes-AI)
- Creado `Proyectos/Rescrip/README.md`
- Actualizados `INDEX.md` y `VARIOS.md` con los nombres corregidos
- Creado `Proyectos/Rescrip/README.md`

## 2026-06-25 — Rescrip v2: portable + PPTX + OCR

- Reescrito `Proyectos/Rescrip/rescrip.py` — portable (CLI args), soporta PDF + PPTX, OCR fallback para escaneados
- Eliminado `Proyectos/Rescrip/pdf_to_markdown_batch.py` (reemplazado por rescrip.py)
- Creado `Proyectos/Rescrip/_proyecto.md` actualizado

## 2026-06-25 — Nuevo proyecto Rescrip

- Creado `Proyectos/Rescrip/_proyecto.md` — conversor PDF → Markdown
- Creado `Proyectos/Rescrip/pdf_to_markdown_batch.py` — script completo con pymupdf4llm, tqdm, frontmatter Obsidian
- Actualizados `INDEX.md` y `Proyectos/VARIOS.md` con el nuevo proyecto

## 2026-06-25 — Organización del vault

- Actualizado `INDEX.md` — nuevas secciones: Estudios/Materias, Herramientas, Archivos sueltos
- Creado `Proyectos/ClassNotes-AI/_proyecto.md` — nodo liviano que linkea a [[Proyectos/ClassNotes-AI/proyecto CLASSNOTES]] + `Prueba completa classnotes/`
- Creado `Proyectos/TelegramAssistant/_proyecto.md` — nodo liviano que linkea a [[Proyectos/TelegramAssistant/TELEGRAM_ASSISTANT]]
- Actualizado `Proyectos/Remember/_proyecto.md` — añadido `Remember.rar`
- Actualizado `Proyectos/OpenClawReplacement/_proyecto.md` — añadido `openclaw-config-schema.json`
- Actualizado `src/onenote_sync.md` — estructura completa + mención de `requirements.txt`
- Enlazados archivos huérfanos: `Practicas de examen/`, `Prueba completa classnotes/`, `requirements.txt`, `Remember.rar`, `openclaw-config-schema.json`, `Sin título.base`, materias de estudio

## 2026-06-25 — Auditoría de over-engineering

### Fase 1: Deletes puros
- Eliminado `ExportWorker.kt` (~95 líneas, duplicado de SummaryWorker)
- Eliminado `arrays.xml` (~25 líneas, array no referenciado)
- Eliminado `res/font/.gitkeep` placeholder

### Fase 2: AppDatabase companion object
- Eliminado singleton manual en `AppDatabase.kt` (~18 líneas)
- Actualizado `AppModule.kt` para usar `Room.databaseBuilder()` directo

### Fase 3: Typography shrink
- Reducido `Type.kt` de 85 → 4 líneas (todo FontFamily.Default)
- Eliminados commented-out fonts y variables intermedias

### Fase 4: SubjectProfileDao
- Eliminado `deleteProfile(profile)` duplicado (~5 líneas)
- Conservado `deleteProfileById(id)`

### Fase 5: ProGuard rules
- Eliminadas reglas muertas: Gson @SerializedName, DelegateWorker, ListenableWorker, Hilt duplicado (~16 líneas)

### Fase 6: Network security config
- Mergeado domain-config de nvidia en base-config (~5 líneas)

### Fase 7: StorageUtil
- Eliminados métodos no usados: getCacheSize, clearCache, getDirectorySize (~14 líneas)

### Fase 8: Colors.xml inline
- Eliminado colors.xml (~15 líneas), único color inlineado en themes.xml

### Fase 9: Planning docs
- Eliminados directorios PLANEAMIENTO/, DOCS/, MODELOS/ (~1,050 líneas)

### Fase 10: Log anterior
- Eliminado connection_log.md anterior (~20 líneas)

**Total líneas eliminadas: ~1,344**
**Dependencias eliminadas: 0**

Reportes detallados por fase en [[Proyectos/Remember/reportes/_reportes]]
[2026-07-07 19:30] CREACIÓN: Proyectos/Lista de agenda/agenda_pomodoro.py — App Pomodoro 15 días con frontend NiceGUI
[2026-07-08 12:05] REESTRUCTURACIÓN: Nueva estructura del vault — Principal.md, Estudio/, Fallas/, Arreglos/, Ideas/_index.md
[2026-07-08 12:05] ACTUALIZACIÓN: AGENTS.md v2 — Reglas de oro, triggers por tipo de tarea, workflow de arreglos
[2026-07-08 12:05] UNIFICACIÓN: projects/ → Proyectos/ (TelegramAssistant, OpenClawReplacement, Skills-claude)
[2026-07-08 12:05] UNIFICACIÓN: TelegramAssistant — 3 ubicaciones fusionadas en Proyectos/TelegramAssistant/
[2026-07-08 12:05] ELIMINACIÓN: Archivos vacíos (PROYECTOS.md, JARVIS.md) y carpeta Lista/ (sin proyecto)
[2026-07-08 12:05] ACTUALIZACIÓN: INDEX.md, Proyectos/VARIOS.md, Proyectos/_index.md sincronizados
[2026-07-08 12:05] CONEXIÓN: JARVIS vinculado a Arreglos/_index.md y Fallas/_index.md (duplicado PROYECTOS ARREGLO/JARVIS/)
[2026-07-08 15:29] INSTALACIÓN: Obsidian v1.8.9 instalado (AppImage extraída) — Vault: /home/aaronsoto/OBSIIDIAN/prueba_de_claude/
[2026-07-08 16:15] LIMPIEZA: Vault reorganizado completamente — projects/, root TelegramAssistant/, root Remember/, Classnotes dispersos, Practicas duplicados, Materias sueltas, src/, etc. limpiados y archivados. 46→21 entradas root.
[2026-07-08 17:00] WIKILINKS: Auditoría completa de conexiones — ~57 wikilinks rotos corregidos (projects/, Classnotes, Remember root, agent prueba 2, src/, Materias/). Todos los proyectos conectados a Principal y VARIOS.
