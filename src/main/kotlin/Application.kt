package com.gonzalinux

import org.springframework.boot.actuate.autoconfigure.web.ManagementContextConfiguration
import org.springframework.boot.autoconfigure.AutoConfigurationExcludeFilter
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.TypeExcludeFilter
import org.springframework.boot.context.properties.ConfigurationPropertiesScan
import org.springframework.boot.runApplication
import org.springframework.context.annotation.ComponentScan
import org.springframework.context.annotation.FilterType
import reactor.core.publisher.Hooks

// Management configs are registered on the management port through META-INF/spring/*.imports. Scanning them
// too would also serve their routes (the unauthenticated /owner dashboard) on the public app port.
// Declaring @ComponentScan replaces the one in @SpringBootApplication, so its two default filters are repeated.
@SpringBootApplication
@ComponentScan(
    excludeFilters = [
        ComponentScan.Filter(type = FilterType.CUSTOM, classes = [TypeExcludeFilter::class]),
        ComponentScan.Filter(type = FilterType.CUSTOM, classes = [AutoConfigurationExcludeFilter::class]),
        ComponentScan.Filter(type = FilterType.ANNOTATION, classes = [ManagementContextConfiguration::class])
    ]
)
@ConfigurationPropertiesScan
class Application

fun main(args: Array<String>) {
    Hooks.enableAutomaticContextPropagation()
    runApplication<Application>(*args)
}
