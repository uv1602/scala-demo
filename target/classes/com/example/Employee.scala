package com.example

import jakarta.persistence._

@Entity
@Table(name = "employee")
case class Employee(
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  var id: Long = 0,

  @Column(nullable = false)
  var name: String = ""
)
