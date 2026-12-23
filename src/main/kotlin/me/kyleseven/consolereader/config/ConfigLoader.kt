package me.kyleseven.consolereader.config

import me.kyleseven.consolereader.ConsoleReader
import org.bukkit.configuration.file.YamlConfiguration
import java.io.File
import java.util.logging.Level

open class ConfigLoader(private val fileName: String) {
    private val plugin = ConsoleReader.instance
    private var configFile = File(plugin.dataFolder, fileName)
    protected var config = loadConfigOrDefault()

    /*
    Throws an exception if the config is invalid.
    YamlConfiguration.loadConfiguration() would return an empty config instead.
     */
    protected fun loadConfig(): YamlConfiguration {
        if (!configFile.exists()) {
            plugin.logger.info("Creating $fileName file...")
            plugin.saveResource(fileName, false)
        } else {
            plugin.logger.info("Loading $fileName file...")
        }

        val loadedConfig = YamlConfiguration()
        loadedConfig.load(configFile)
        return loadedConfig
    }

    private fun loadConfigOrDefault(): YamlConfiguration {
        return try {
            loadConfig()
        } catch (e: Exception) {
            plugin.logger.log(Level.SEVERE, "Could not load $fileName. Using the default config.", e)
            YamlConfiguration.loadConfiguration(plugin.getResource(fileName)!!.reader())
        }
    }
}