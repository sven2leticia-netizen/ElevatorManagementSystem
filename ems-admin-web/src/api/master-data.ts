import { http } from './http'

interface ApiEnvelope<T> {
  code: string
  message: string
  data: T
}

export interface PageResponse<T> {
  records: T[]
  pageNo: number
  pageSize: number
  total: number
}

export interface PageQuery {
  keyword?: string
  status?: string
  pageNo: number
  pageSize: number
}

export interface Customer {
  id: number
  customerCode: string
  customerName: string
  creditCode?: string
  contactName?: string
  contactPhone?: string
  address?: string
  status: string
  remark?: string
}

export interface CustomerPayload {
  customerCode: string
  customerName: string
  creditCode?: string
  contactName?: string
  contactPhone?: string
  address?: string
  status: string
  remark?: string
}

export interface Project {
  id: number
  customerId: number
  projectCode: string
  projectName: string
  address?: string
  contactName?: string
  contactPhone?: string
  status: string
  remark?: string
}

export interface ProjectPayload {
  customerId: number | null
  projectCode: string
  projectName: string
  address?: string
  contactName?: string
  contactPhone?: string
  status: string
  remark?: string
}

export interface ElevatorType {
  id: number
  typeCode: string
  typeName: string
  status: string
  remark?: string
}

export interface ElevatorTypePayload {
  typeCode: string
  typeName: string
  status: string
  remark?: string
}

export interface Elevator {
  id: number
  elevatorCode: string
  elevatorName: string
  customerId: number
  projectId: number
  locationText?: string
  typeId: number
  brand?: string
  model?: string
  registerCode?: string
  factoryCode?: string
  commissionedDate?: string
  maintenanceCycleDays: number
  nextMaintenanceDate?: string
  status: string
  remark?: string
}

export interface ElevatorPayload {
  elevatorCode: string
  elevatorName: string
  customerId: number | null
  projectId: number | null
  locationText?: string
  typeId: number | null
  brand?: string
  model?: string
  registerCode?: string
  factoryCode?: string
  commissionedDate?: string
  maintenanceCycleDays: number | null
  nextMaintenanceDate?: string
  status: string
  remark?: string
}

export interface Maintainer {
  id: number
  userId?: number
  employeeNo: string
  realName: string
  mobile?: string
  teamName?: string
  certificateNo?: string
  skillTags?: string
  status: string
  remark?: string
}

export interface MaintainerPayload {
  employeeNo: string
  realName: string
  mobile?: string
  teamName?: string
  certificateNo?: string
  skillTags?: string
  status: string
  remark?: string
}

function unwrap<T>(response: { data: ApiEnvelope<T> }): T {
  return response.data.data
}

function compactParams(query: PageQuery) {
  return {
    pageNo: query.pageNo,
    pageSize: query.pageSize,
    keyword: query.keyword || undefined,
    status: query.status || undefined,
  }
}

export async function listCustomers(query: PageQuery): Promise<PageResponse<Customer>> {
  return unwrap(await http.get<ApiEnvelope<PageResponse<Customer>>>('/admin/customers', { params: compactParams(query) }))
}

export async function createCustomer(payload: CustomerPayload): Promise<Customer> {
  return unwrap(await http.post<ApiEnvelope<Customer>>('/admin/customers', payload))
}

export async function updateCustomer(id: number, payload: CustomerPayload): Promise<Customer> {
  return unwrap(await http.put<ApiEnvelope<Customer>>(`/admin/customers/${id}`, payload))
}

export async function deleteCustomer(id: number): Promise<void> {
  await http.delete<ApiEnvelope<void>>(`/admin/customers/${id}`)
}

export async function listProjects(query: PageQuery): Promise<PageResponse<Project>> {
  return unwrap(await http.get<ApiEnvelope<PageResponse<Project>>>('/admin/projects', { params: compactParams(query) }))
}

export async function createProject(payload: ProjectPayload): Promise<Project> {
  return unwrap(await http.post<ApiEnvelope<Project>>('/admin/projects', payload))
}

export async function updateProject(id: number, payload: ProjectPayload): Promise<Project> {
  return unwrap(await http.put<ApiEnvelope<Project>>(`/admin/projects/${id}`, payload))
}

export async function deleteProject(id: number): Promise<void> {
  await http.delete<ApiEnvelope<void>>(`/admin/projects/${id}`)
}

export async function listElevatorTypes(query: PageQuery): Promise<PageResponse<ElevatorType>> {
  return unwrap(
    await http.get<ApiEnvelope<PageResponse<ElevatorType>>>('/admin/elevator-types', {
      params: compactParams(query),
    }),
  )
}

export async function createElevatorType(payload: ElevatorTypePayload): Promise<ElevatorType> {
  return unwrap(await http.post<ApiEnvelope<ElevatorType>>('/admin/elevator-types', payload))
}

export async function updateElevatorType(id: number, payload: ElevatorTypePayload): Promise<ElevatorType> {
  return unwrap(await http.put<ApiEnvelope<ElevatorType>>(`/admin/elevator-types/${id}`, payload))
}

export async function deleteElevatorType(id: number): Promise<void> {
  await http.delete<ApiEnvelope<void>>(`/admin/elevator-types/${id}`)
}

export async function listElevators(query: PageQuery): Promise<PageResponse<Elevator>> {
  return unwrap(await http.get<ApiEnvelope<PageResponse<Elevator>>>('/admin/elevators', { params: compactParams(query) }))
}

export async function createElevator(payload: ElevatorPayload): Promise<Elevator> {
  return unwrap(await http.post<ApiEnvelope<Elevator>>('/admin/elevators', payload))
}

export async function updateElevator(id: number, payload: ElevatorPayload): Promise<Elevator> {
  return unwrap(await http.put<ApiEnvelope<Elevator>>(`/admin/elevators/${id}`, payload))
}

export async function deleteElevator(id: number): Promise<void> {
  await http.delete<ApiEnvelope<void>>(`/admin/elevators/${id}`)
}

export async function listMaintainers(query: PageQuery): Promise<PageResponse<Maintainer>> {
  return unwrap(await http.get<ApiEnvelope<PageResponse<Maintainer>>>('/admin/maintainers', { params: compactParams(query) }))
}

export async function createMaintainer(payload: MaintainerPayload): Promise<Maintainer> {
  return unwrap(await http.post<ApiEnvelope<Maintainer>>('/admin/maintainers', payload))
}

export async function updateMaintainer(id: number, payload: MaintainerPayload): Promise<Maintainer> {
  return unwrap(await http.put<ApiEnvelope<Maintainer>>(`/admin/maintainers/${id}`, payload))
}

export async function deleteMaintainer(id: number): Promise<void> {
  await http.delete<ApiEnvelope<void>>(`/admin/maintainers/${id}`)
}
