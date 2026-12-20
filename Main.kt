

fun main() {
    val cities = mutableListOf<City>()
    val citiesCount = (5..10).random()
    for (i in 1..citiesCount)
        cities.add(City("City$i"))
    //println(cities)

    val routes = mutableListOf<Route>()
    for (i in 0 until cities.size) {
        for (j in i + 1 until cities.size) {
            for (k in 1..3) {
                val rand = (1..100).random()
                if (rand < 40) {
                    var typeOfRoad: RoadType? = null
                    if ((1..2).random() == 1) {
                        when (k) {
                            1 -> typeOfRoad = RoadType.air
                            2 -> typeOfRoad = RoadType.water
                            3 -> typeOfRoad = RoadType.ground
                        }
                    }
                    typeOfRoad?.let {
                        routes.add(
                            Route(
                                cities[i], cities[j],
                                (20..150).random().toDouble(), typeOfRoad
                            )
                        )
                    }
                }

            }
        }

    }
    //println(routes)

    val start = City("City2")
    val end = City("City4")
    val shortestPaths = algorithmDijkstra(start, end, routes, cities)
    printPath(start, end, shortestPaths)
}

data class WhereFrom(var distance: Double, var city: City?, var roadType: RoadType?)

fun algorithmDijkstra(start: City, end: City, routes: List<Route>, cities: List<City>): MutableMap<City, WhereFrom> {
    val myRoute = mutableMapOf<City, WhereFrom>()
    for (city in cities) {
        myRoute[city] = WhereFrom(Double.POSITIVE_INFINITY, null, null)
    }
    myRoute[start] = WhereFrom(0.0, null, null)

    val notVisitedCities = myRoute.keys.toMutableSet()

    while (notVisitedCities.isNotEmpty()) {
        val currentCity = notVisitedCities.minByOrNull { myRoute.getValue(it).distance } ?: break
        val currentDistance = myRoute.getValue(currentCity).distance

        if (currentCity == end || currentDistance == Double.POSITIVE_INFINITY) {
            break
        }

        notVisitedCities.remove(currentCity)

        for (route in routes) {
            if (route.from != currentCity || route.to !in notVisitedCities) continue

            val newDistance = currentDistance + route.distance
            val neighbor = myRoute.getValue(route.to)
            if (newDistance < neighbor.distance) {
                neighbor.distance = newDistance
                neighbor.city = currentCity
                neighbor.roadType = route.type
            }
        }
    }
    return myRoute
}

fun printPath(start: City, end: City, shortestPaths: Map<City, WhereFrom>) {
    val endInfo = shortestPaths[end]
    if (endInfo == null || endInfo.distance == Double.POSITIVE_INFINITY) {
        println("Путь из $start в $end не найден")
        return
    }

    val steps = mutableListOf<String>()
    var current: City? = end
    while (current != null && current != start) {
        val info = shortestPaths.getValue(current)
        steps.add("${info.roadType} -> $current")
        current = info.city
    }
    steps.add(start.toString())

    println("Кратчайший путь из $start в $end (${endInfo.distance}): ${steps.reversed().joinToString(" -- ")}")
}

abstract class Transport {
    abstract var speed: Double
    abstract var cost: Float
}

class AirTransport : Transport() {
    override var speed: Double = 850.0
    override var cost: Float = 800f
}

class WaterTransport : Transport() {
    override var speed: Double = 45.0
    override var cost: Float = 200f
}

class GroundTransport : Transport() {
    override var speed: Double = 80.0
    override var cost: Float = 500f
}

enum class RoadType {
    air, water, ground
}

class Route(val from: City, val to: City, var distance: Double, val type: RoadType) {
    override fun toString(): String {
        return from.toString() + " -> " + to.toString() + " by " + type +
                " distance is " + distance
    }
}

data class City(val name: String) {
    override fun toString(): String {
        return name
    }
}
