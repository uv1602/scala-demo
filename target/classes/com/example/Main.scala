package com.example

import java.sql.{Connection, ResultSet}
import java.util.Properties
import com.zaxxer.hikari.{HikariConfig, HikariDataSource}
import com.yugabyte.ysql.YBClusterAwareDataSource

object Main {
  def main(args: Array[String]): Unit = {

    // JDBC URL (Yugabyte Cluster-Aware)
    val jdbcUrl = "jdbc:yugabytedb://127.0.0.1:5433/yugabyte"

    // Setup cluster-aware datasource (optional but recommended)
    val ybDs = new YBClusterAwareDataSource()
    ybDs.setUrl(jdbcUrl)
    ybDs.setUser("yugabyte")
    ybDs.setPassword("yugabyte")
    ybDs.setAdditionalEndpoints("")       // or remove
ybDs.setTopologyKeys("")             // or remove


    // Setup HikariCP properties
    val poolProps = new Properties()
    poolProps.setProperty("dataSourceClassName", "com.yugabyte.ysql.YBClusterAwareDataSource")
    poolProps.setProperty("maximumPoolSize", "10")
    poolProps.setProperty("dataSource.serverName", "127.0.0.1")
    poolProps.setProperty("dataSource.portNumber", "5433")
    poolProps.setProperty("dataSource.databaseName", "yugabyte")
    poolProps.setProperty("dataSource.user", "yugabyte")
    poolProps.setProperty("dataSource.password", "yugabyte")
    poolProps.setProperty("dataSource.additionalEndpoints", "127.0.0.2:5433,127.0.0.3:5433")
    poolProps.setProperty("dataSource.topologyKeys", "cloud1.region1.zone1,cloud1.region2.zone2")
    poolProps.setProperty("poolName", "YBConnectionPool")

    // Initialize Hikari connection pool
    val hikariConfig = new HikariConfig(poolProps)
    hikariConfig.validate()
    val ds = new HikariDataSource(hikariConfig)

    var conn: Connection = null
    try {
      conn = ds.getConnection()
      println("✅ Connected to YugabyteDB successfully using HikariCP!")

      val stmt = conn.createStatement()
      val rs: ResultSet = stmt.executeQuery("SELECT * FROM employee")

      while (rs.next()) {
        println(s"Employee => ID: ${rs.getInt("id")}, Name: ${rs.getString("name")}")
      }

      rs.close()
      stmt.close()
    } catch {
      case e: Exception => e.printStackTrace()
    } finally {
if (conn != null) conn.close()
if (ds != null) ds.close()

    }
  }
}
