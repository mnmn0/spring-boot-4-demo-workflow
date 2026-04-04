import { Construct } from "constructs";
import * as cdk from "aws-cdk-lib";
import * as ec2 from "aws-cdk-lib/aws-ec2";
import * as apigwv2 from "aws-cdk-lib/aws-apigatewayv2";
import { HttpServiceDiscoveryIntegration } from "aws-cdk-lib/aws-apigatewayv2-integrations";
import * as servicediscovery from "aws-cdk-lib/aws-servicediscovery";

export interface ApiGatewayProps {
  readonly vpc: ec2.IVpc;
  readonly ecsSg: ec2.ISecurityGroup;
  readonly discoveryService: servicediscovery.IService;
}

export class ApiGateway extends Construct {
  public readonly httpApi: apigwv2.IHttpApi;
  public readonly vpcLinkSg: ec2.ISecurityGroup;

  constructor(scope: Construct, id: string, props: ApiGatewayProps) {
    super(scope, id);

    const vpcLinkSg = new ec2.SecurityGroup(this, "VpcLinkSg", {
      vpc: props.vpc,
      description: "API Gateway VPC Link",
    });
    this.vpcLinkSg = vpcLinkSg;

    props.ecsSg.addIngressRule(vpcLinkSg, ec2.Port.tcp(8080));
    vpcLinkSg.addEgressRule(props.ecsSg, ec2.Port.tcp(8080));

    const vpcLink = new apigwv2.VpcLink(this, "VpcLink", {
      vpc: props.vpc,
      subnets: { subnetType: ec2.SubnetType.PUBLIC },
      securityGroups: [vpcLinkSg],
    });

    const integration = new HttpServiceDiscoveryIntegration(
      "Integration",
      props.discoveryService,
      { vpcLink },
    );

    const httpApi = new apigwv2.HttpApi(this, "HttpApi", {
      defaultIntegration: integration,
    });
    this.httpApi = httpApi;

    new cdk.CfnOutput(this, "ApiEndpoint", {
      value: httpApi.apiEndpoint,
      description: "API Gateway HTTP API endpoint URL",
    });
  }
}
