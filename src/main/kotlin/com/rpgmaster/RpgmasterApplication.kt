package com.rpgmaster

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

import org.springframework.cloud.openfeign.EnableFeignClients

@SpringBootApplication
@EnableFeignClients
class RpgmasterApplication

fun main(args: Array<String>) {
	runApplication<RpgmasterApplication>(*args)
}
