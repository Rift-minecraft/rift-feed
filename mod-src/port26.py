#!/usr/bin/env python3
"""Uebersetzt den gemeinsamen Rift-Quellcode (MC 1.21.x) fuer MC 26.x: Rendering heisst dort "extract", Screen-Zugriff laeuft ueber Compat. Aufruf: port26.py <java-Ordner>"""
import re, sys, pathlib
root = pathlib.Path(sys.argv[1])
for f in root.rglob('*.java'):
    t = f.read_text(encoding='utf-8'); o = t
    t = t.replace('net.minecraft.client.gui.GuiGraphics;', 'net.minecraft.client.gui.GuiGraphicsExtractor;')
    t = re.sub(r'\bGuiGraphics\b', 'GuiGraphicsExtractor', t)
    t = t.replace('.drawString(', '.text(').replace('.drawCenteredString(', '.centeredText(')
    t = re.sub(r'public void render\(GuiGraphicsExtractor', 'public void extractRenderState(GuiGraphicsExtractor', t)
    t = re.sub(r'super\.render\(', 'super.extractRenderState(', t)
    t = re.sub(r'\.render\(g,', '.extractRenderState(g,', t)
    t = t.replace('renderBackground(', 'extractBackground(').replace('renderTransparentBackground(', 'extractTransparentBackground(')
    t = t.replace('renderWithTooltipAndSubtitles', 'extractRenderStateWithTooltipAndSubtitles')
    t = re.sub(r'\bmc\.screen\b', 'de.rift.mod.Compat.screen(mc)', t)
    if f.name in ('GuiMixin.java', 'GuiBossMixin.java'):
        t = t.replace('net.minecraft.client.gui.Gui;', 'net.minecraft.client.gui.Hud;').replace('@Mixin(Gui.class)', '@Mixin(Hud.class)')
        t = t.replace('method = "render"', 'method = "extractRenderState"').replace('renderBossOverlay(', 'extractBossOverlay(')
    t = t.replace('renderEntityInInventoryFollowsMouse(', 'extractEntityInInventoryFollowsMouse(')
    t = t.replace('mc.options.hideGui', 'de.rift.mod.Compat.hideGui(mc)')
    t = t.replace('net.minecraft.client.gui.components.PlayerFaceRenderer.draw(', 'net.minecraft.client.gui.components.PlayerFaceExtractor.extractRenderState(')
    if t != o: f.write_text(t, encoding='utf-8')
