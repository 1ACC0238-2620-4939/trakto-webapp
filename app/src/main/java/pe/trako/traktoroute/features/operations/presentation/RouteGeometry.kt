package pe.trako.traktoroute.features.operations.presentation

internal data class MapLatLng(val lat: Double, val lon: Double) {
    fun isValid(): Boolean = lat.isFinite() && lon.isFinite() && lat in -90.0..90.0 && lon in -180.0..180.0
    fun isRenderable(): Boolean = isValid() && lat in -85.05112878..85.05112878
}

/** Strict Google encoded polyline precision 5. Rejects incomplete or malformed payloads. */
internal object PolylineDecoder {
    fun decode(encoded: String?): List<MapLatLng> {
        if (encoded.isNullOrBlank() || encoded.length > 2_000_000) return emptyList()
        var index = 0
        var lat = 0L
        var lon = 0L
        val points = ArrayList<MapLatLng>()
        fun readDelta(): Long? {
            var value = 0L
            var shift = 0
            while (index < encoded.length && shift <= 30) {
                val c = encoded[index++].code - 63
                if (c !in 0..63) return null
                value = value or ((c and 31).toLong() shl shift)
                if ((c and 32) == 0) return if ((value and 1L) != 0L) (value shr 1).inv() else value shr 1
                shift += 5
            }
            return null
        }
        while (index < encoded.length) {
            lat += readDelta() ?: return emptyList()
            lon += readDelta() ?: return emptyList()
            val point = MapLatLng(lat / 100000.0, lon / 100000.0)
            if (!point.isValid()) return emptyList()
            points.add(point)
        }
        return points
    }
}

internal object RouteGeometry {
    fun route(encoded: String?): List<MapLatLng> = PolylineDecoder.decode(encoded).let { points ->
        if (points.size >= 2 && points.all { it.isRenderable() } && points.any { it != points.first() }) points else emptyList()
    }
    fun bounds(origin: MapLatLng, destination: MapLatLng, route: List<MapLatLng>, gps: MapLatLng?): List<MapLatLng> =
        (route + listOfNotNull(origin, destination, gps)).filter { it.isRenderable() }.distinct()

    private fun coordinates(p: MapLatLng): String = "[${p.lon},${p.lat}]"
    private fun pin(p: MapLatLng, kind: String): String =
        """{"type":"Feature","properties":{"kind":"$kind"},"geometry":{"type":"Point","coordinates":${coordinates(p)}}}"""

    fun geoJson(origin: MapLatLng, destination: MapLatLng, route: List<MapLatLng>, gps: MapLatLng?): String {
        val features = mutableListOf<String>()
        if (route.size >= 2 && route.all { it.isRenderable() } && route.any { it != route.first() }) {
            features += """{"type":"Feature","properties":{"kind":"route"},"geometry":{"type":"LineString","coordinates":[${route.joinToString(",") { coordinates(it) }}]}}"""
        }
        if (origin.isRenderable()) features += pin(origin, "origin")
        if (destination.isRenderable()) features += pin(destination, "destination")
        if (gps?.isRenderable() == true) features += pin(gps, "gps")
        return """{"type":"FeatureCollection","features":[${features.joinToString(",") }]}"""
    }
}
