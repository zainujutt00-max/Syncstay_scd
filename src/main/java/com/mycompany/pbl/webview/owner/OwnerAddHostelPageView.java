package com.mycompany.pbl.webview.owner;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.model.OsmPlace;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class OwnerAddHostelPageView extends AbstractJavaPageView {
    public OwnerAddHostelPageView() {
        super("owner/add-hostel");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        String buildingName = Html.str(Html.model(model, "buildingName"), "");
        String hostelSide = Html.str(Html.model(model, "hostelSide"), "Boys");
        String rentPerMonth = Html.str(Html.model(model, "rentPerMonth"), "25000");
        String location = Html.str(Html.model(model, "location"), "");
        String locationSearchQuery = Html.str(Html.model(model, "locationSearchQuery"), "");
        String locationSearchStatus = Html.model(model, "locationSearchStatus");
        List<OsmPlace> locationSearchResults = Html.model(model, "locationSearchResults");
        int numFloors = intAttr(model, "numFloors", 2);
        List<Integer> floorRoomCounts = floorCounts(model, numFloors);

        String floorFields = buildFloorFields(numFloors, floorRoomCounts);
        String searchHidden = buildPreservationFields(buildingName, hostelSide, rentPerMonth, location, numFloors, floorRoomCounts);
        String searchResults = buildSearchResults(locationSearchResults, locationSearchQuery, buildingName, hostelSide,
                rentPerMonth, location, numFloors, floorRoomCounts);
        String statusHtml = locationSearchStatus != null && !String.valueOf(locationSearchStatus).isBlank()
                ? "<p class=\"map-status\">" + Html.esc(locationSearchStatus) + "</p>"
                : "";

        String header = PageLayout.ownerHeader(model, "Add Hostel");
        String body = header + """
                <div class="container">
                  %s
                  %s
                  <div class="card" style="margin-bottom:1rem">
                    <h3 class="form-section-title">Location search</h3>
                    <form method="get" action="/owner/hostels/add">
                      %s
                      <label>Search location</label>
                      <div class="map-search-row">
                        <input name="locationSearch" type="text" placeholder="City or area" value="%s"/>
                        <button type="submit" class="btn btn-secondary">Search</button>
                      </div>
                    </form>
                    %s
                    %s
                  </div>
                  <form method="post" action="/owner/hostels/add" class="card">
                    <label>Hostel Name</label>
                    <input name="buildingName" required value="%s"/>
                    <label>Hostel Side</label>
                    <select name="hostelSide" required>
                      <option value="Boys"%s>Boys</option>
                      <option value="Girls"%s>Girls</option>
                    </select>
                    <label>Location address</label>
                    <input name="location" required placeholder="Address" value="%s"/>
                    <h3 class="form-section-title" style="margin-top:1.25rem">Floors &amp; rooms</h3>
                    <label>Number of floors</label>
                    <input id="numFloorsInput" name="numFloors" type="number" min="1" max="20" value="%d"/>
                    <div id="floorFieldsContainer">%s</div>
                    <label>Monthly rent (PKR)</label>
                    <input name="rentPerMonth" type="number" min="1" step="500" value="%s" required/>
                    <button type="submit" class="btn btn-primary">Submit Registration Request</button>
                  </form>
                  %s
                </div>
                """.formatted(
                PageLayout.ownerNav("hostels"),
                PageLayout.alerts(model),
                searchHidden,
                Html.esc(locationSearchQuery),
                statusHtml,
                searchResults,
                Html.esc(buildingName),
                "Boys".equals(hostelSide) ? " selected" : "",
                "Girls".equals(hostelSide) ? " selected" : "",
                Html.esc(location),
                numFloors,
                floorFields,
                Html.esc(rentPerMonth),
                floorFieldsScript(floorRoomCounts));

        return PageLayout.page(model, "Add Hostel — SyncStay", body);
    }

    private static String floorFieldsScript(List<Integer> initialCounts) {
        String initialJson = initialCounts.stream()
                .map(String::valueOf)
                .collect(java.util.stream.Collectors.joining(",", "[", "]"));
        return """
                <script>
                (function() {
                  const initialCounts = %s;
                  const container = document.getElementById('floorFieldsContainer');
                  const numFloorsInput = document.getElementById('numFloorsInput');
                  if (!container || !numFloorsInput) return;

                  function clampFloors(n) {
                    return Math.max(1, Math.min(20, n || 1));
                  }

                  function renderFloorFields() {
                    const numFloors = clampFloors(parseInt(numFloorsInput.value, 10));
                    numFloorsInput.value = numFloors;
                    const existing = Array.from(container.querySelectorAll('input[name="floorRooms"]'))
                      .map(el => parseInt(el.value, 10))
                      .filter(n => !Number.isNaN(n) && n > 0);
                    container.innerHTML = '';
                    for (let f = 1; f <= numFloors; f++) {
                      const rooms = existing[f - 1] ?? initialCounts[f - 1] ?? 4;
                      const label = document.createElement('label');
                      label.textContent = 'Floor ' + f + ' rooms';
                      const input = document.createElement('input');
                      input.name = 'floorRooms';
                      input.type = 'number';
                      input.min = '1';
                      input.max = '50';
                      input.value = String(rooms);
                      input.required = true;
                      container.appendChild(label);
                      container.appendChild(input);
                    }
                  }

                  numFloorsInput.addEventListener('input', renderFloorFields);
                  numFloorsInput.addEventListener('change', renderFloorFields);
                  renderFloorFields();
                })();
                </script>
                """.formatted(initialJson);
    }

    private static String buildFloorFields(int numFloors, List<Integer> floorRoomCounts) {
        StringBuilder sb = new StringBuilder();
        for (int f = 1; f <= numFloors; f++) {
            int rooms = f <= floorRoomCounts.size() ? floorRoomCounts.get(f - 1) : 4;
            sb.append("<label>Floor ").append(f).append(" rooms</label>");
            sb.append("<input name=\"floorRooms\" type=\"number\" min=\"1\" max=\"50\" value=\"")
                    .append(rooms).append("\" required/>");
        }
        return sb.toString();
    }

    private static String buildPreservationFields(String buildingName, String hostelSide, String rentPerMonth,
                                                  String location, int numFloors, List<Integer> floorRoomCounts) {
        StringBuilder sb = new StringBuilder();
        sb.append("<input type=\"hidden\" name=\"buildingName\" value=\"").append(Html.esc(buildingName)).append("\"/>");
        sb.append("<input type=\"hidden\" name=\"hostelSide\" value=\"").append(Html.esc(hostelSide)).append("\"/>");
        sb.append("<input type=\"hidden\" name=\"rentPerMonth\" value=\"").append(Html.esc(rentPerMonth)).append("\"/>");
        sb.append("<input type=\"hidden\" name=\"location\" value=\"").append(Html.esc(location)).append("\"/>");
        sb.append("<input type=\"hidden\" name=\"numFloors\" value=\"").append(numFloors).append("\"/>");
        for (int count : floorRoomCounts) {
            sb.append("<input type=\"hidden\" name=\"floorRooms\" value=\"").append(count).append("\"/>");
        }
        return sb.toString();
    }

    private static String buildSearchResults(List<OsmPlace> results, String query, String buildingName,
                                             String hostelSide, String rentPerMonth, String location,
                                             int numFloors, List<Integer> floorRoomCounts) {
        if (results == null || results.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder("<ul class=\"map-results\">");
        for (OsmPlace place : results) {
            String href = "/owner/hostels/add?locationSearch=" + urlEnc(query)
                    + "&pickedLocation=" + urlEnc(place.getDisplayName())
                    + "&buildingName=" + urlEnc(buildingName)
                    + "&hostelSide=" + urlEnc(hostelSide)
                    + "&rentPerMonth=" + urlEnc(rentPerMonth)
                    + "&location=" + urlEnc(place.getDisplayName())
                    + "&numFloors=" + numFloors
                    + floorRoomsQuery(floorRoomCounts);
            sb.append("<li><a href=\"").append(href).append("\">")
                    .append(Html.esc(place.getDisplayName())).append("</a></li>");
        }
        sb.append("</ul>");
        return sb.toString();
    }

    private static String floorRoomsQuery(List<Integer> counts) {
        StringBuilder sb = new StringBuilder();
        for (int c : counts) {
            sb.append("&floorRooms=").append(c);
        }
        return sb.toString();
    }

    private static int intAttr(Map<String, ?> model, String key, int fallback) {
        Object v = model.get(key);
        if (v instanceof Number n) {
            return Math.max(1, n.intValue());
        }
        return fallback;
    }

    @SuppressWarnings("unchecked")
    private static List<Integer> floorCounts(Map<String, ?> model, int numFloors) {
        List<Integer> fromModel = Html.model(model, "floorRoomCounts");
        List<Integer> counts = new ArrayList<>();
        if (fromModel != null && !fromModel.isEmpty()) {
            counts.addAll(fromModel);
        }
        while (counts.size() < numFloors) {
            counts.add(4);
        }
        if (counts.size() > numFloors) {
            return new ArrayList<>(counts.subList(0, numFloors));
        }
        return counts;
    }

    private static String urlEnc(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return java.net.URLEncoder.encode(value, java.nio.charset.StandardCharsets.UTF_8);
    }
}
