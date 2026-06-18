package com.mycompany.pbl.webview.owner;

import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.mycompany.pbl.model.HostelRegistrationRequest;
import com.mycompany.pbl.webview.AbstractJavaPageView;
import com.mycompany.pbl.webview.Html;
import com.mycompany.pbl.webview.PageLayout;

import jakarta.servlet.http.HttpServletRequest;

@Component
public class OwnerRequestsPageView extends AbstractJavaPageView {
    public OwnerRequestsPageView() {
        super("owner/requests");
    }

    @Override
    protected String buildHtml(Map<String, ?> model, HttpServletRequest request) {
        List<HostelRegistrationRequest> myRequests = Html.model(model, "myRequests");

        StringBuilder content = new StringBuilder();
        content.append("<h3>My Hostel Registration Requests</h3>");
        if (Html.isEmpty(myRequests)) {
            content.append("<p>No registration requests yet. <a href=\"/owner/hostels/add\">Add a hostel</a>.</p>");
        } else {
            for (HostelRegistrationRequest r : myRequests) {
                content.append(OwnerViewParts.hostelRegistrationCard(r));
            }
        }

        return PageLayout.ownerShell(model, "Requests — Owner", "Requests", "requests", content.toString());
    }
}
