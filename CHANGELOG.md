# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.0.0+mc26.x] - 2026-12-18

### Added
- Initial release of **GearProgress** (`1.0.0+mc26.x`) for Paper, Purpur, Folia, Spigot, and CraftBukkit on Minecraft **26.4** and **26.4.1** (**MAIN**), with **26.1.x, 26.2, and 26.3** (**SUPPORT**) in the unified `mc26.x` distribution (Java 25).
- Dedicated **1.21.x** (**SUPPORT**) compatibility line maintained on `support/mc-1.21.x` (`1.0.0+mc1.21.x`, Java 21).
- Hexagonal architecture with pure Java `core` and `application` modules (`gearprogress-core`, `gearprogress-application`).
- Multi-tier equipment progression for Armor, Tools, Weapons, Shield, and Elytra.
- Flexible unlock conditions: `always`, `never`, `timer` (relative duration syntax), `date` (ISO-8601), and `command`.
- Configurable per-tier restriction policies: craft, use, equip, pickup, inventory move, and enchantment gating (`allow-enchantments`).
- Asynchronous SQLite persistence with single-writer executor (`SingleWriterPersistenceExecutor`) and WAL mode.
- Native Brigadier command tree on Paper/Folia (`/gearprogress`), classic command executor and tab completer on Spigot, PlaceholderAPI expansion (`%gearprogress_*%`), and interactive GUI overview (`/gearprogress gui`).
- Adventure MiniMessage internationalization with bundled English (`en-US`) and Polish (`pl-PL`) catalogs.
- Deterministic dual-distribution packaging (`gearprogress-1.0.0-mc26.x-paper-purpur-folia.jar` and `gearprogress-1.0.0-mc26.x-spigot-bukkit.jar`) with SHA-256 verification.
