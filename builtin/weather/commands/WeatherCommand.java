/*
 * Decompiled with Jarxplore.
 */
package com.hypixel.hytale.builtin.weather.commands;

import com.hypixel.hytale.builtin.weather.commands.WeatherGetCommand;
import com.hypixel.hytale.builtin.weather.commands.WeatherResetCommand;
import com.hypixel.hytale.builtin.weather.commands.WeatherSetCommand;
import com.hypixel.hytale.server.core.command.system.AbstractCommand;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractCommandCollection;

public class WeatherCommand
extends AbstractCommandCollection {
    public WeatherCommand() {
        super("weather", "server.commands.weather.desc");
        this.addSubCommand((AbstractCommand)new WeatherSetCommand());
        this.addSubCommand((AbstractCommand)new WeatherGetCommand());
        this.addSubCommand((AbstractCommand)new WeatherResetCommand());
    }
}

