package com.example.worldclock.data

import java.time.ZoneId
import java.util.Locale

/**
 * One selectable city. [zoneId] is an IANA time-zone id, for example "Asia/Shanghai".
 */
data class City(
  val id: String,
  val name: String,
  val englishName: String,
  val country: String,
  val countryEnglish: String,
  val zoneId: String,
  /** Optional common alternative names, used only for search. */
  val aliases: String = "",
) {
  val zone: ZoneId = ZoneId.of(zoneId)

  /**
   * Lower-case searchable words. "America/New_York" becomes "america", "new" and "york",
   * so users can search by city, country, alias or IANA time-zone id.
   */
  val searchTokens: List<String> =
    listOf(name, englishName, country, countryEnglish, aliases, zoneId)
      .flatMap { it.lowercase(Locale.ROOT).split(SEARCH_SEPARATOR) }
      .filter { it.isNotEmpty() }
      .distinct()
}

private val SEARCH_SEPARATOR = Regex("[^\\p{L}\\p{N}]+")

/**
 * Offline catalogue of major cities around the world. It is the only source of city data in the app.
 */
object CityCatalog {

  val cities: List<City> = listOf(
    // Asia
    City("beijing", "北京", "Beijing", "中国", "China", "Asia/Shanghai", "Peking"),
    City("shanghai", "上海", "Shanghai", "中国", "China", "Asia/Shanghai"),
    City("hong_kong", "香港", "Hong Kong", "中国香港", "Hong Kong, China", "Asia/Hong_Kong", "HK"),
    City("taipei", "台北", "Taipei", "中国台湾", "Taiwan, China", "Asia/Taipei"),
    City("tokyo", "东京", "Tokyo", "日本", "Japan", "Asia/Tokyo"),
    City("osaka", "大阪", "Osaka", "日本", "Japan", "Asia/Tokyo"),
    City("seoul", "首尔", "Seoul", "韩国", "South Korea", "Asia/Seoul", "Korea"),
    City("ulaanbaatar", "乌兰巴托", "Ulaanbaatar", "蒙古", "Mongolia", "Asia/Ulaanbaatar"),
    City("singapore", "新加坡", "Singapore", "新加坡", "Singapore", "Asia/Singapore"),
    City("bangkok", "曼谷", "Bangkok", "泰国", "Thailand", "Asia/Bangkok"),
    City("hanoi", "河内", "Hanoi", "越南", "Vietnam", "Asia/Ho_Chi_Minh"),
    City("ho_chi_minh", "胡志明市", "Ho Chi Minh City", "越南", "Vietnam", "Asia/Ho_Chi_Minh", "Saigon"),
    City("phnom_penh", "金边", "Phnom Penh", "柬埔寨", "Cambodia", "Asia/Phnom_Penh"),
    City("yangon", "仰光", "Yangon", "缅甸", "Myanmar", "Asia/Yangon"),
    City("jakarta", "雅加达", "Jakarta", "印度尼西亚", "Indonesia", "Asia/Jakarta"),
    City("kuala_lumpur", "吉隆坡", "Kuala Lumpur", "马来西亚", "Malaysia", "Asia/Kuala_Lumpur"),
    City("manila", "马尼拉", "Manila", "菲律宾", "Philippines", "Asia/Manila"),
    City("new_delhi", "新德里", "New Delhi", "印度", "India", "Asia/Kolkata"),
    City("mumbai", "孟买", "Mumbai", "印度", "India", "Asia/Kolkata", "Bombay"),
    City("karachi", "卡拉奇", "Karachi", "巴基斯坦", "Pakistan", "Asia/Karachi"),
    City("dhaka", "达卡", "Dhaka", "孟加拉国", "Bangladesh", "Asia/Dhaka"),
    City("kathmandu", "加德满都", "Kathmandu", "尼泊尔", "Nepal", "Asia/Kathmandu"),
    City("colombo", "科伦坡", "Colombo", "斯里兰卡", "Sri Lanka", "Asia/Colombo"),
    City("dubai", "迪拜", "Dubai", "阿联酋", "United Arab Emirates", "Asia/Dubai", "UAE"),
    City("riyadh", "利雅得", "Riyadh", "沙特阿拉伯", "Saudi Arabia", "Asia/Riyadh"),
    City("doha", "多哈", "Doha", "卡塔尔", "Qatar", "Asia/Qatar"),
    City("tehran", "德黑兰", "Tehran", "伊朗", "Iran", "Asia/Tehran"),
    City("jerusalem", "耶路撒冷", "Jerusalem", "以色列", "Israel", "Asia/Jerusalem"),
    City("istanbul", "伊斯坦布尔", "Istanbul", "土耳其", "Turkey", "Europe/Istanbul", "Turkiye"),
    City("almaty", "阿拉木图", "Almaty", "哈萨克斯坦", "Kazakhstan", "Asia/Almaty"),
    City("tashkent", "塔什干", "Tashkent", "乌兹别克斯坦", "Uzbekistan", "Asia/Tashkent"),

    // Europe
    City("london", "伦敦", "London", "英国", "United Kingdom", "Europe/London", "UK Britain"),
    City("paris", "巴黎", "Paris", "法国", "France", "Europe/Paris"),
    City("berlin", "柏林", "Berlin", "德国", "Germany", "Europe/Berlin"),
    City("rome", "罗马", "Rome", "意大利", "Italy", "Europe/Rome"),
    City("madrid", "马德里", "Madrid", "西班牙", "Spain", "Europe/Madrid"),
    City("lisbon", "里斯本", "Lisbon", "葡萄牙", "Portugal", "Europe/Lisbon"),
    City("amsterdam", "阿姆斯特丹", "Amsterdam", "荷兰", "Netherlands", "Europe/Amsterdam"),
    City("brussels", "布鲁塞尔", "Brussels", "比利时", "Belgium", "Europe/Brussels"),
    City("vienna", "维也纳", "Vienna", "奥地利", "Austria", "Europe/Vienna"),
    City("zurich", "苏黎世", "Zurich", "瑞士", "Switzerland", "Europe/Zurich"),
    City("stockholm", "斯德哥尔摩", "Stockholm", "瑞典", "Sweden", "Europe/Stockholm"),
    City("oslo", "奥斯陆", "Oslo", "挪威", "Norway", "Europe/Oslo"),
    City("copenhagen", "哥本哈根", "Copenhagen", "丹麦", "Denmark", "Europe/Copenhagen"),
    City("helsinki", "赫尔辛基", "Helsinki", "芬兰", "Finland", "Europe/Helsinki"),
    City("athens", "雅典", "Athens", "希腊", "Greece", "Europe/Athens"),
    City("moscow", "莫斯科", "Moscow", "俄罗斯", "Russia", "Europe/Moscow"),
    City("kyiv", "基辅", "Kyiv", "乌克兰", "Ukraine", "Europe/Kyiv", "Kiev"),
    City("warsaw", "华沙", "Warsaw", "波兰", "Poland", "Europe/Warsaw"),
    City("budapest", "布达佩斯", "Budapest", "匈牙利", "Hungary", "Europe/Budapest"),
    City("dublin", "都柏林", "Dublin", "爱尔兰", "Ireland", "Europe/Dublin"),
    City("prague", "布拉格", "Prague", "捷克", "Czechia", "Europe/Prague", "Czech Republic"),
    City("reykjavik", "雷克雅未克", "Reykjavik", "冰岛", "Iceland", "Atlantic/Reykjavik"),

    // North America, Central America and the Caribbean
    City("new_york", "纽约", "New York", "美国", "United States", "America/New_York", "USA US"),
    City("washington", "华盛顿", "Washington", "美国", "United States", "America/New_York", "USA US"),
    City("boston", "波士顿", "Boston", "美国", "United States", "America/New_York", "USA US"),
    City("chicago", "芝加哥", "Chicago", "美国", "United States", "America/Chicago", "USA US"),
    City("denver", "丹佛", "Denver", "美国", "United States", "America/Denver", "USA US"),
    City("los_angeles", "洛杉矶", "Los Angeles", "美国", "United States", "America/Los_Angeles", "USA US"),
    City("san_francisco", "旧金山", "San Francisco", "美国", "United States", "America/Los_Angeles", "USA US"),
    City("seattle", "西雅图", "Seattle", "美国", "United States", "America/Los_Angeles", "USA US"),
    City("anchorage", "安克雷奇", "Anchorage", "美国", "United States", "America/Anchorage", "USA US"),
    City("honolulu", "檀香山", "Honolulu", "美国", "United States", "Pacific/Honolulu", "USA US"),
    City("toronto", "多伦多", "Toronto", "加拿大", "Canada", "America/Toronto"),
    City("vancouver", "温哥华", "Vancouver", "加拿大", "Canada", "America/Vancouver"),
    City("montreal", "蒙特利尔", "Montreal", "加拿大", "Canada", "America/Toronto"),
    City("mexico_city", "墨西哥城", "Mexico City", "墨西哥", "Mexico", "America/Mexico_City"),
    City("havana", "哈瓦那", "Havana", "古巴", "Cuba", "America/Havana"),
    City("panama_city", "巴拿马城", "Panama City", "巴拿马", "Panama", "America/Panama"),
    City("san_juan", "圣胡安", "San Juan", "波多黎各", "Puerto Rico", "America/Puerto_Rico"),

    // South America
    City("sao_paulo", "圣保罗", "Sao Paulo", "巴西", "Brazil", "America/Sao_Paulo"),
    City("rio_de_janeiro", "里约热内卢", "Rio de Janeiro", "巴西", "Brazil", "America/Sao_Paulo"),
    City("buenos_aires", "布宜诺斯艾利斯", "Buenos Aires", "阿根廷", "Argentina", "America/Argentina/Buenos_Aires"),
    City("santiago", "圣地亚哥", "Santiago", "智利", "Chile", "America/Santiago"),
    City("lima", "利马", "Lima", "秘鲁", "Peru", "America/Lima"),
    City("bogota", "波哥大", "Bogota", "哥伦比亚", "Colombia", "America/Bogota"),
    City("caracas", "加拉加斯", "Caracas", "委内瑞拉", "Venezuela", "America/Caracas"),

    // Africa
    City("cairo", "开罗", "Cairo", "埃及", "Egypt", "Africa/Cairo"),
    City("casablanca", "卡萨布兰卡", "Casablanca", "摩洛哥", "Morocco", "Africa/Casablanca"),
    City("algiers", "阿尔及尔", "Algiers", "阿尔及利亚", "Algeria", "Africa/Algiers"),
    City("tunis", "突尼斯", "Tunis", "突尼斯", "Tunisia", "Africa/Tunis"),
    City("lagos", "拉各斯", "Lagos", "尼日利亚", "Nigeria", "Africa/Lagos"),
    City("accra", "阿克拉", "Accra", "加纳", "Ghana", "Africa/Accra"),
    City("dakar", "达喀尔", "Dakar", "塞内加尔", "Senegal", "Africa/Dakar"),
    City("addis_ababa", "亚的斯亚贝巴", "Addis Ababa", "埃塞俄比亚", "Ethiopia", "Africa/Addis_Ababa"),
    City("nairobi", "内罗毕", "Nairobi", "肯尼亚", "Kenya", "Africa/Nairobi"),
    City("kinshasa", "金沙萨", "Kinshasa", "刚果（金）", "DR Congo", "Africa/Kinshasa"),
    City("dar_es_salaam", "达累斯萨拉姆", "Dar es Salaam", "坦桑尼亚", "Tanzania", "Africa/Dar_es_Salaam"),
    City("johannesburg", "约翰内斯堡", "Johannesburg", "南非", "South Africa", "Africa/Johannesburg"),
    City("cape_town", "开普敦", "Cape Town", "南非", "South Africa", "Africa/Johannesburg"),

    // Oceania
    City("sydney", "悉尼", "Sydney", "澳大利亚", "Australia", "Australia/Sydney"),
    City("melbourne", "墨尔本", "Melbourne", "澳大利亚", "Australia", "Australia/Melbourne"),
    City("brisbane", "布里斯班", "Brisbane", "澳大利亚", "Australia", "Australia/Brisbane"),
    City("adelaide", "阿德莱德", "Adelaide", "澳大利亚", "Australia", "Australia/Adelaide"),
    City("perth", "珀斯", "Perth", "澳大利亚", "Australia", "Australia/Perth"),
    City("auckland", "奥克兰", "Auckland", "新西兰", "New Zealand", "Pacific/Auckland"),
    City("wellington", "惠灵顿", "Wellington", "新西兰", "New Zealand", "Pacific/Auckland"),
    City("suva", "苏瓦", "Suva", "斐济", "Fiji", "Pacific/Fiji"),
    City("port_moresby", "莫尔兹比港", "Port Moresby", "巴布亚新几内亚", "Papua New Guinea", "Pacific/Port_Moresby"),
    City("noumea", "努美阿", "Noumea", "新喀里多尼亚", "New Caledonia", "Pacific/Noumea"),
    City("papeete", "帕皮提", "Papeete", "法属波利尼西亚", "French Polynesia", "Pacific/Tahiti"),
    City("nuuk", "努克", "Nuuk", "格陵兰", "Greenland", "America/Nuuk"),
  )

  val defaultCityIds: List<String> = listOf("beijing", "tokyo", "london", "new_york", "sydney")

  private val citiesById: Map<String, City> = cities.associateBy(City::id)

  fun find(id: String): City? = citiesById[id]

  /**
   * Case-insensitive, word-prefix search across Chinese/English city names, countries, aliases
   * and IANA zone ids. Multiple terms must all match. One- and two-character terms require a
   * whole-word match, which keeps short codes such as "UK" precise.
   */
  fun search(query: String): List<City> {
    val terms = query
      .trim()
      .lowercase(Locale.ROOT)
      .split(SEARCH_SEPARATOR)
      .filter { it.isNotEmpty() }
    if (terms.isEmpty()) return cities
    return cities.filter { city ->
      terms.all { term ->
        if (term.length <= 2) {
          city.searchTokens.any { it == term }
        } else {
          city.searchTokens.any { it.startsWith(term) }
        }
      }
    }
  }
}
