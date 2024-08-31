package org.apache.dolphinscheduler.api.facade;

import com.jiron.common.core.context.SecurityContextHolder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.dolphinscheduler.api.annotation.FacadeAuth;
import org.apache.dolphinscheduler.api.controller.BaseController;
import org.apache.dolphinscheduler.api.exceptions.ApiException;
import org.apache.dolphinscheduler.api.service.ProjectService;
import org.apache.dolphinscheduler.api.utils.Result;
import org.apache.dolphinscheduler.common.constants.Constants;
import org.apache.dolphinscheduler.dao.entity.User;
import org.apache.dolphinscheduler.plugin.task.api.utils.ParameterUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import static org.apache.dolphinscheduler.api.enums.Status.CREATE_PROJECT_ERROR;

@RestController
@RequestMapping("facade/projects")
public class ProjectFacade extends BaseController {

    @Autowired
    private ProjectService projectService;

    @FacadeAuth
    @GetMapping()
    public Result queryProjectListPaging(
            @RequestParam(value = "searchVal", required = false) String searchVal,
            @RequestParam("pageSize") Integer pageSize,
            @RequestParam("pageNo") Integer pageNo) {

        User loginUser = SecurityContextHolder.get(Constants.SESSION_USER, User.class);
        checkPageParams(pageNo, pageSize);
        searchVal = ParameterUtils.handleEscapes(searchVal);
        return projectService.queryProjectListPaging(loginUser, pageSize, pageNo, searchVal);
    }

    /**
     * create project
     *
     * @param projectName project name
     * @param description description
     * @return returns an error if it exists
     */
    @Operation(summary = "create", description = "CREATE_PROJECT_NOTES")
    @Parameters({
            @Parameter(name = "projectName", description = "PROJECT_NAME", schema = @Schema(implementation = String.class)),
            @Parameter(name = "description", description = "PROJECT_DESC", schema = @Schema(implementation = String.class))
    })
    @PostMapping()
    @ResponseStatus(HttpStatus.OK)
    @ApiException(CREATE_PROJECT_ERROR)
    @FacadeAuth
    public Result createProject(
            @RequestParam("projectName") String projectName,
            @RequestParam(value = "description", required = false) String description) {
        User loginUser = SecurityContextHolder.get(Constants.SESSION_USER, User.class);
        return projectService.createProject(loginUser, projectName, description);
    }
}

