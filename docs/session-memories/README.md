# Session Memory Files

This directory contains memory files from Claude Code sessions for backup and transfer to other workstations.

## Files

- **DY-session-20260522.jsonl** - Current Drama Interactive Platform project session (full conversation history)
- **BIYESHEJI-MEMORY.md** - Memory file from BIYESHEJI project
- **BIYESHEJI-session-latest.jsonl** - Latest session from BIYESHEJI project

## Purpose

These files preserve the complete conversation history and context from Claude Code sessions. When switching to a new workstation:

1. Copy these files to your `.claude/projects/` directory
2. Restore the appropriate project directory structure
3. Continue working with full context preserved

## File Descriptions

### JSONL Files
- Contain complete conversation history (user messages, assistant responses, tool calls)
- Include all context, decisions, and code implementations
- Large file size (1-3MB) due to comprehensive session data

### MEMORY.md Files
- Contain explicit memory entries saved during sessions
- Include user preferences, project context, and key decisions
- Smaller, human-readable markdown format

## Project Information

**Drama Interactive Platform (DY)**
- Android client + Spring Boot backend
- Real-time video interaction with AI-generated content
- Location: `D:\DY`

**BIYESHEJI**
- Graduation design project
- Location: `D:\BIYESHEJI`

## Date

Created: 2026-05-22
Last Updated: 2026-05-22