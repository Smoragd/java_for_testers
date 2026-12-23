package ru.smoragd.mantis.manager;

import biz.futureware.mantis.rpc.soap.client.MantisConnectLocator;
import biz.futureware.mantis.rpc.soap.client.MantisConnectPortType;
import biz.futureware.mantis.rpc.soap.client.ObjectRef;
import ru.smoragd.mantis.model.IssueData;

import javax.xml.rpc.ServiceException;
import java.math.BigInteger;
import java.net.MalformedURLException;
import java.net.URL;
import java.rmi.RemoteException;

public class SoapApiHelper extends HelperBase{

    MantisConnectPortType mantis;

    public SoapApiHelper(ApplicationManager manager) {
        super(manager);
        try {
            mantis = new MantisConnectLocator().getMantisConnectPort(new URL(manager.property("soap.endpoint")));
        } catch (ServiceException | MalformedURLException e) {
            throw new RuntimeException(e);
        }
    }

    public void createIssue(IssueData issueData) {
        try {
            //получаем список категорий
            var categories = mantis.mc_project_get_categories(
                    manager.property("web.usename"),
                    manager.property("web.password"),
                    BigInteger.valueOf(issueData.project()));//передаем идентификатор проекта
            //создаем объект класса IssueData - не нашего модельного, а из документации SOAP
            var issue = new biz.futureware.mantis.rpc.soap.client.IssueData();
            //заполняем объект IssueData тестовыми данными: summary, description, project, category
            issue.setSummary(issueData.summary());
            issue.setDescription(issueData.description());
            var projectId = new ObjectRef();
            projectId.setId(BigInteger.valueOf(issueData.project()));
            issue.setProject(projectId);
            issue.setCategory(categories[0]);//берем первый элемент массива существующих категорий
            //создаем баг-репорт по документации SOAP
            mantis.mc_issue_add(
                    manager.property("web.usename"),
                    manager.property("web.password"),
                    issue);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }

    }

}
