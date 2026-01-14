# Changelog

## 2026-01-06

### Subscription Trial + Reminder Emails

Added a 7-day trial for Pro subscriptions at the Razorpay level and automated trial emails.

**Backend (`DueDraft Backend/src/services/razorpay.service.ts`, `DueDraft Backend/src/services/emailservice.ts`, `DueDraft Backend/src/index.ts`, `prisma/schema.prisma`):**

- Pro subscriptions now set `start_at` +7 days in Razorpay
- Trial start email sent on subscription authentication
- Daily reminder job (every 6 hours) emails users one day before trial ends
- Added `trialStartAt`, `trialEndAt`, `trialReminderSentAt` fields to Subscription

---

### Company User Single-Company Enforcement

Restricted company users to a single company and aligned onboarding/search flows.

**Backend (`DueDraft Backend/src/api/web/company/*`, `DueDraft Backend/src/api/web/ca-team/*`, `prisma/schema.prisma`):**

- Enforced unique `companyUserId` on Company
- Blocked creating/accepting invites when a company user already has a company

**Frontend (`DueDraft/src/redux/features/interfaces/interfaces.ts`, `DueDraft/src/pages/workspace/OnboardCompanySelect.tsx`, `DueDraft/src/pages/compliance/NewQuestionnaire.tsx`):**

- Updated company user types to a single `company` reference
- Prevented onboarding existing company users and redirected to tasks

---

### Team Join Request Notifications + Workspace Badge

Notified team owners/admins when a company requests to join and surfaced pending counts in the workspace.

**Backend (`DueDraft Backend/src/api/web/company/company.controller.ts`, `DueDraft Backend/src/services/emailservice.ts`):**

- Added team join request email to owner/admin recipients

**Frontend (`DueDraft/src/pages/WorkspaceMembers.tsx`):**

- Added Workspace Requests button with pending request badge

---

### CA Onboarding Fee Payments

Added one-time onboarding fee payments for CA teams (one payment = one company).

**Backend (`DueDraft Backend/src/api/web/ca-team/*`, `DueDraft Backend/src/services/razorpay.service.ts`, `prisma/schema.prisma`):**
- Added `CaOnboardingPayment` model and `onboardingFeeInr` on `CaTeam`
- New endpoints to create/verify onboarding fee orders and check available credits
- Company onboarding now requires a paid onboarding fee and consumes one payment per company
- Default onboarding fee fallback set to INR 5000 when not configured

**Frontend (`DueDraft/src/App.tsx`, `DueDraft/src/pages/workspace/OnboardCompanySelect.tsx`, `DueDraft/src/redux/features/caTeamSlice.ts`):**
- CA onboarding gated to Enterprise tier
- Added onboarding fee payment flow with Razorpay checkout
- Default onboarding fee display fallback to INR 5000

## 2026-01-05

### Enterprise/Pro Gating Adjustments

Aligned Pro/Enterprise gating for onboarding and company pages with configurable ProGate messaging.

**Frontend (`DueDraft/src/components/ProGate.tsx`, `DueDraft/src/App.tsx`, `DueDraft/src/pages/compliance/NewQuestionnaire.tsx`):**

- ProGate now accepts `requiredTier`, `title`, and `description` props with sensible defaults
- `/onboarding/questionnaire` blocks PRO users after their first company and shows an unclosable upgrade overlay
- `/companies` and `/companies/:companyId` are gated to Enterprise users

---

### Company-User CA Invite Flow

Implemented a company-user to CA invite flow with email verification, auto-role selection on registration, and team creation on acceptance.

**Backend (`DueDraft Backend/src/api/web/company/*` + `prisma/schema.prisma`):**

- Added `CompanyCaInvite` model + `CompanyCaInviteStatus` enum and migration
- New endpoints: `POST /web/company/invite-ca`, `GET /web/company/verify-invite/:inviteCode`, `POST /web/company/accept-invite`
- Acceptance creates a new CA team, links company to team, grants folder access, and upgrades CA subscription to `ENTERPRISE`
- Added `/web/company/check-email` to block invites to existing users

**Backend (`DueDraft Backend/src/services/emailservice.ts`):**

- Added CA invite email template and sender

**Frontend (`DueDraft/src/pages/compliance/NewCompanies.tsx`, `DueDraft/src/pages/compliance/MyTasks.tsx`):**

- Unified Request Team + Invite CA into a tabbed modal
- Added invite email validation with existing-user checks and inline status messaging
- Updated company-user tables to show assigned team, pending requests, and view actions

---

## 2026-01-02

### Bug Fixes - File View Access for Team Owners

Fixed issue where team owners could see files in the requirements list but couldn't view/download them.

**Backend (`src/api/web/file/file.repository.ts`):**

- Updated `getFileById` to check folder access permissions in addition to file ownership
  - First checks if user owns the file directly
  - Falls back to checking if user has folder access via `FolderAccess` table
- Updated `canAccessFolder` to include team owner check
  - Added `team.ownerId === caUser.id` condition to OR clause
  - Team owners now have same folder access as admins/managers

---

### Role-Based Companies Page

Split the Companies page into two separate views based on user role.

**Frontend (`src/pages/Companies.tsx`):**

- **CompanyUserCompaniesView**: For company users (non-CA)

  - Shows companies owned by the user
  - Uses `getAllCompanies` from companySlice
  - Table columns: Company, Contact, CA Team, Assigned CA, Compliances count, Status
  - "View Tasks" action to navigate to my-tasks page

- **CACompaniesView**: For CA users with role-based access
  - **Owner/Admin**: See all companies in the team
  - **Manager/Member**: See only companies assigned to them
  - Filter logic: `isOwnerOrAdmin ? companies : companies.filter(c => c.assignedCaId === user?.caUser?.id)`
  - Shows compliance items count for each company
  - Admin/Manager can invite company users and assign/reassign CAs
  - "Onboard Company" button only for those with `canManageCompanies` permission

---

### WorkspaceMembers - Company Count and Assignment

Added company assignment count display and assign company functionality to WorkspaceMembers page.

**Backend (`src/api/web/ca-team/ca-team.repository.ts`):**

- Updated `getTeamMembers` to include assigned company count per member
- Returns `_count: { assignedCompanies: number }` for each member

**Frontend (`src/redux/features/interfaces/interfaces.ts`):**

- Added `_count?: { assignedCompanies: number }` to `CaTeamMember` interface

**Frontend (`src/pages/WorkspaceMembers.tsx`):**

- Added "Companies" column showing count of assigned companies per member
- Added "Assign" button for admins to assign companies to team members
- Added Assign Company Dialog with dropdown of unassigned companies
- Shows compliance count for each company in dropdown

---

### Bug Fixes - Team Folder Access for Requirements & Documents

**Backend (`src/api/web/requirement/requirement.repository.ts`):**

- Updated `getCompanyByComplianceItemId` to include team owner and admin/manager user IDs
- Returns `teamId` and `teamAdminUserIds` array for folder access management

**Backend (`src/api/web/file/file.controller.ts`):**

- Updated `uploadFileController` to grant EDITOR folder access to team owner and admin/manager members
- When a file is uploaded for a compliance item, all team admins now get access to the company folder

---

### Bug Fixes - MyTasks Team Display & Folder Access

**Backend (`src/api/web/company/company.repository.ts`):**

- Fixed `getAllCompanies` to return `caTeam` field (was returning `team`, frontend expected `caTeam`)
- Fixed `getCompanyById` to return `caTeam` field for consistency
- Added `grantTeamFolderAccess` helper function to grant folder access when accepting join requests
- Modified `acceptTeamJoinRequest` to grant EDITOR access to team owner and admin/manager members for all company folders

---

### CA Team Join Request Approval Page

Added the CA-side functionality for team owners/managers to review and approve/reject company join requests.

#### Frontend Changes (DueDraft)

**Redux Slice (`src/redux/features/caTeamSlice.ts`):**

- Added state: `joinRequests`, `joinRequestsLoading`
- Added thunks: `getTeamJoinRequests`, `acceptJoinRequest`, `rejectJoinRequest`
- Added extraReducers for all three thunks

**Redux Slice (`src/redux/features/companySlice.ts`):**

- Fixed type imports: added `TeamSearchResult`, `TeamJoinRequest`
- Fixed thunk parameter types: `getCompanyPendingRequest`, `cancelTeamRequest` now expect object parameters
- Added missing extraReducers for: `searchTeams`, `requestTeamAssignment`, `getCompanyPendingRequest`, `cancelTeamRequest`

**TeamRequests Page (`src/pages/TeamRequests.tsx`):**

- New page for CA team owners/managers to view pending join requests
- Table view with company details, contact info, message, status, and request date
- Status filter (Pending, Accepted, Rejected, All)
- Accept/Reject actions with confirmation dialogs
- Pending request count badge in header
- Authorization check for owners/admins/managers only

**Routes (`src/App.tsx`):**

- Added route: `/workspace/requests` → `TeamRequests`

---

### Team Join Request Flow (Company User → CA Team)

Changed the company assignment flow so that company users request to join a CA team instead of directly assigning a CA. Team owners/managers must approve the request.

#### Backend Changes (DueDraft Backend)

**Schema (`prisma/schema.prisma`):**

- Added `TeamJoinRequestStatus` enum: `PENDING`, `ACCEPTED`, `REJECTED`, `CANCELLED`
- Added `TeamJoinRequest` model
- Added relations: `CaTeam.joinRequests`, `Company.teamJoinRequests`

**Repository (`src/api/web/company/company.repository.ts`):**

- `searchTeams`, `createTeamJoinRequest`, `getTeamJoinRequests`, `acceptTeamJoinRequest`, `rejectTeamJoinRequest`, `getCompanyPendingRequest`, `cancelTeamJoinRequest`

**Routes (`src/api/web/company/company.routes.ts`):**

- Team search, request, accept, reject, cancel endpoints added

#### Frontend Changes (DueDraft)

**Redux Slice (`src/redux/features/companySlice.ts`):**

- Added state: `teams`, `teamsLoading`, `pendingRequest`
- Added thunks: `searchTeams`, `requestTeamAssignment`, `getCompanyPendingRequest`, `cancelTeamRequest`

**MyTasks Page (`src/pages/compliance/MyTasks.tsx`):**

- Changed from "Assign CA" to "Request CA Team" flow
- Company users search for teams by name, owner name, or email
- Shows pending request status with cancel option

---

## 2025-12-31

### PaymentPage UI Redesign

Redesigned the checkout/payment page with a cleaner, more minimal design and dark theme support.

#### Frontend Changes (DueDraft)

**PaymentPage (`src/pages/PaymentPage.tsx`):**

- Removed excessive gradients, shadows, and decorative elements
- Added framer-motion animations:
  - Page entrance fade + slide animation
  - Input focus scale animation
  - Validation checkmarks pop-in animation
  - Error messages height animation
  - Coupon state transitions
  - Price update animations
  - Pay button hover/tap feedback
- Added dark theme support using semantic color tokens (`bg-background`, `text-foreground`, `border-border`, etc.)
- Simplified layout with better visual hierarchy
- Removed "What's Included" list (not needed on checkout)
- Streamlined trust indicators to minimal inline badges
- Icons change color when field is focused

---

### WorkspaceMembers Page Redesign

Redesigned the team members page to match the Companies page layout with table view and pagination.

#### Frontend Changes (DueDraft)

**WorkspaceMembers (`src/pages/WorkspaceMembers.tsx`):**

- **Layout Changes:**

  - Removed Card wrapper, now uses page-level layout
  - Header section with `border-b` separator (matches Dashboard/Companies)
  - Team name as page title with member count
  - "Add Member" button in header (for admins/managers)

- **Table View:**

  - Columns: Member (avatar + name), Email, Role, Actions
  - Rounded border around table
  - Muted header row background
  - Role badges (Owner, Admin, Manager, Member)

- **Pagination:**

  - 10 items per page
  - Shows "Showing X to Y of Z members"
  - Previous/Next buttons with page numbers
  - Disabled state for boundary pages

- **Auto-Search for Adding Members:**

  - Removed manual search button
  - Auto-searches after 2+ characters with 300ms debounce
  - Search icon inside input with loading spinner
  - Results limited to 10

- **Remove Member Confirmation:**
  - Added AlertDialog for remove confirmation
  - Shows member name in warning message
  - Destructive styling with warning icon
  - Loading state during removal

**New Component (`src/components/ui/alert-dialog.tsx`):**

- Added AlertDialog component from Radix UI
- Includes: AlertDialog, AlertDialogTrigger, AlertDialogContent, AlertDialogHeader, AlertDialogFooter, AlertDialogTitle, AlertDialogDescription, AlertDialogAction, AlertDialogCancel

**Package Updates:**

- Added `@radix-ui/react-alert-dialog` dependency

#### Backend Changes (DueDraft Backend)

**Repository (`src/api/web/ca-team/ca-team.repository.ts`):**

- Fixed `addCaUserToTeam` to handle re-adding previously removed members
- Previously failed with unique constraint error when adding a removed member back
- Now checks for existing inactive membership and reactivates it instead of creating new record
- Logic:
  1. Check if CA is active in any team (error if so)
  2. Check if inactive membership exists for this specific team
  3. If found → UPDATE to reactivate with new role
  4. If not found → CREATE new membership

---

## 2025-12-30

### CA Invite Flow - Immediate Compliance Generation

Changed the invite flow to generate compliance items immediately when CA invites a user, instead of waiting for the user to accept.

#### Backend Changes (DueDraft Backend)

**Schema (`prisma/schema.prisma`):**

- Added `PENDING_ACCEPTANCE` status to `CompanyStatus` enum
- Added `INACTIVE` status to `ComplianceItemStatus` enum

**Repository (`src/api/web/company/company.repository.ts`):**

- Updated `saveComplianceItemsAndUpdateCompany` to accept optional `companyStatus` parameter (defaults to `ACTIVE`)

**Controller (`src/api/web/company/company.controller.ts`):**

- Updated `runAiTasks` to accept optional `companyStatus` parameter and pass to save function

**CA Team Controller (`src/api/web/ca-team/ca-team.controller.ts`):**

- `createCompanyForTeamController`: Now runs AI tasks for **both** existing user and invite flows
  - Existing user flow: `companyStatus = ACTIVE`
  - Invite flow: `companyStatus = PENDING_ACCEPTANCE`
- `acceptCompanyUserInviteController`: Now activates company (changes status to `ACTIVE`) instead of running AI tasks
- Added `activateCompany` import from repository

**CA Team Repository (`src/api/web/ca-team/ca-team.repository.ts`):**

- Added `activateCompany()` function to set company status to `ACTIVE`

**Flow Summary:**
| Step | Action | Company Status |
|------|--------|----------------|
| 1 | CA invites user with questionnaire | `AWAITING_ONBOARDING` → AI runs → `PENDING_ACCEPTANCE` |
| 2 | Compliance items generated | (items created immediately) |
| 3 | User accepts invite | `PENDING_ACCEPTANCE` → `ACTIVE` |

---

### runAiTasks Body Format Fix

Fixed the body format sent to the AI API to match expected array structure.

#### Backend Changes (DueDraft Backend)

**Controller (`src/api/web/company/company.controller.ts`):**

- Updated `runAiTasks` function signature to expect arrays:
  - `answers: Array<{ id: string; value: any }>`
  - `compliances: Array<{ category: string; items: string[] }>`
- Fixed `createCompanyController` to pass arrays instead of objects

**CA Team Controller (`src/api/web/ca-team/ca-team.controller.ts`):**

- Fixed `createCompanyForTeamController`: Removed `.reduce()` that converted arrays to objects
- Fixed `acceptCompanyUserInviteController`: Converted DB format to array format

**Expected Body Format (matching sample.json):**

```json
{
  "answers": [{ "id": "entity_type", "value": "private_limited" }, ...],
  "compliances": [{ "category": "CORP", "items": [...] }, ...]
}
```

---

### Block CA Users from Invite Flow

Prevented CA users from being invited as company users in the onboarding flow.

#### Frontend Changes (DueDraft)

**OnboardCompanySelect (`src/pages/workspace/OnboardCompanySelect.tsx`):**

- Updated `canContinue` logic to block ALL existing users (not just company users)
- Updated `handleContinue` validation with specific error messages:
  - Existing company user: "This user is already registered as a company user..."
  - Existing CA/other user: "This email belongs to an existing user (possibly a CA)..."
- Updated UI to show amber warning for all existing users
- New user flow unchanged: "Email available - invitation will be sent"

---

### CA Team Invite Role Field

Added `role` field to `CaTeamInvite` model to store the intended role when inviting a CA team member.

#### Backend Changes (DueDraft Backend)

**Schema (`prisma/schema.prisma`):**

- Added `role` field to `CaTeamInvite` model with type `CaTeamRole` (default: `MEMBER`)

**Repository (`src/api/web/ca-team/ca-team.repository.ts`):**

- Updated `createTeamInvite` to store `role` in the invite record
- Changed return from `{ invite, role }` to `{ invite }` (role now in invite object)

**Controller (`src/api/web/ca-team/ca-team.controller.ts`):**

- Updated destructuring to use `{ invite }` instead of `{ invite, role }`
- Changed all references to use `invite.role`

---

### Chat MessageSender Enum Fix

Fixed TypeScript error in chat repository and updated MessageSender enum to use `USER` and `ASSISTANT`.

#### Backend Changes (DueDraft Backend)

**Schema (`prisma/schema.prisma`):**

- Changed `MessageSender` enum from `USER, CA, SYSTEM` to `USER, ASSISTANT`

**Repository (`src/api/web/chat/chat.repository.ts`):**

- Added `MessageSender` import from `@prisma/client`
- Changed `sender` parameter type from `string` to `MessageSender`

**Controller (`src/api/web/chat/chat.controller.ts`):**

- Added `MessageSender` import
- Changed string literals to enum values: `"user"` → `MessageSender.USER`, `"assistant"` → `MessageSender.ASSISTANT`

#### Frontend Changes (DueDraft)

**Interfaces (`src/redux/features/interfaces/interfaces.ts`):**

- Added `MessageSender` type: `'USER' | 'ASSISTANT'`
- Added `Message` interface with typed `sender` field

**ChatPage (`src/pages/ChatPage.tsx`):**

- Updated sender comparisons from lowercase to uppercase: `'user'` → `'USER'`, `'assistant'` → `'ASSISTANT'`

---

### CA Company Onboarding - Existing User Flow Fix

Fixed the issue where onboarding answers were not being saved to the database when a CA creates a company for an existing user, causing compliance items to not be generated.

#### Backend Changes (DueDraft Backend)

**Repository (`src/api/web/ca-team/ca-team.repository.ts`):**

- Added onboarding answers saving logic for existing user flow (when `companyUserId` is provided)
- Previously, answers were only saved for the invite flow (`inviteEmail`)
- Added filtering to exclude `contact_email`, `contact_phone`, `company_name` from onboarding answers before saving
- Applied same filtering to invite flow answers

**Flow Summary:**

- Existing user flow: Company created → User linked → Answers saved (filtered) → AI tasks run
- Invite flow: Company created → Invite sent → Answers saved (filtered) → AI tasks run after invite acceptance

---

## 2025-12-26

### Contract Party Data Structure Migration

Aligned frontend with backend's normalized party data structure. The backend now stores contract parties in a separate `ContractParty` relation instead of flat fields.

#### Frontend Changes (DueDraft)

**Interfaces (`src/redux/features/interfaces/drafttypes.ts`):**

- Added `LegalEntityType` type: `'INDIVIDUAL' | 'COMPANY' | 'PARTNERSHIP' | 'LLP'`
- Added `ContractParty` interface with `id`, `contractId`, `legalEntityType`, `name`, `address`, `createdAt`, `updatedAt`
- Updated `Contract` interface: replaced flat party fields (`partyA`, `partyB`, `partyAName`, etc.) with `parties: ContractParty[]`

**DraftContract Page (`src/pages/contract/DraftContract.tsx`):**

- Updated `useEffect` to read party data from `parties` array instead of flat fields
- Reads `parties[0]` for Party A data and `parties[1]` for Party B data

**DraftPolicy Page (`src/pages/contract/DraftPolicy.tsx`):**

- Same updates as DraftContract.tsx for party data reading

**ContractLibrary Page (`src/pages/contract/ContractLibrary.tsx`):**

- Merged "Party A" and "Party B" columns into single "Parties" column
- Party names now displayed line-separated using `.map()` over `contract.parties`
- Updated `colSpan` from 7 to 6 for empty/loading states

**ManageContracts Page (`src/pages/contract/ManageContracts.tsx`):**

- Same column merge as ContractLibrary.tsx
- Updated `colSpan` from 6 to 5 for empty/loading states

### Send to Counterparty Fix for DraftContract

Fixed the "Send to Counterparty" button on the DraftContract page which was showing "coming soon" instead of actually sending invitations.

**DraftContract Page (`src/pages/contract/DraftContract.tsx`):**

- Added `collaborateContract` thunk import from draftSlice
- Added `user` selector from auth state for sender name
- Updated `handleConfirm` function to call `collaborateContract` API instead of showing placeholder toast
- Now properly sends collaboration invitations to counterparty emails

### Resolution File Linking Fix

Fixed the resolution save flow where the PDF file was being uploaded but not linked to the resolution record.

**resolutionSlice.ts:**

- Changed `fileId` parameter to `draftFileId` to match backend expectation
- Updated thunk types and API call payload

**DraftResolution.tsx:**

- Changed `fileId` to `draftFileId` when calling `saveResolution`

**Resolutions.tsx:**

- Changed all `resolution.file` references to `resolution.draftFile` to match backend response
- Fixed view button to open PDF in new tab using `draftFile.id`
- Fixed e-sign functionality to use `draftFile.id`

### Multi-Signer E-Sign Support for Resolutions

Updated the resolution e-signing flow to support multiple signers instead of single signer.

**signSlice.ts (`src/redux/features/signSlice.ts`):**

- Added `SignerInput` interface with `email`, `name?`, `signType`, `reason?` fields
- Added `sendForSigning` thunk that accepts `resolutionId` or `contractId` with a `signers` array
- Calls `POST /web/sign/send` endpoint with multiple signers payload

**Resolutions.tsx (`src/pages/contract/Resolutions.tsx`):**

- Replaced single signer state with multi-signer state (`signers`, `currentSigner`, `signSuccess`)
- Added `handleAddSigner()` function with email validation and duplicate check
- Added `handleRemoveSigner()` function to remove signers from the list
- Updated `handleCreateSignRequest()` to use `sendForSigning` thunk with signers array
- Updated dialog UI with signers list display and add signer form
- Updated imports: added `Trash2`, `UserPlus` icons; imported `sendForSigning`, `SignerInput`

### Resolution Model Sync Fix

Fixed the Resolution interface to use `draftFile` instead of `file` to match backend response, which was causing the "Send for Signing" button to be disabled.

**resolutionSlice.ts (`src/redux/features/resolutionSlice.ts`):**

- Changed `file?: FileModel | null` to `draftFile?: FileModel | null` in `Resolution` interface

**Resolutions.tsx (`src/pages/contract/Resolutions.tsx`):**

- Updated all `resolution.file` references to `resolution.draftFile`

### Sign Types and SignatureDetail Page Sync

Synced the sign slice types and SignatureDetail page with the backend data structure.

**signTypes.ts (`src/redux/features/interfaces/signTypes.ts`):**

- Added `authenticationUrl` to `SignerInfo` interface
- Added `ContractInfo` and `ResolutionInfo` interfaces
- Updated `SignRequest` interface:
  - Removed `fileId`, `originalFileName`, `fileSize`, `mimeType` fields
  - Added `resolutionId`, `expireInDays` fields
  - Added `contract`, `resolution`, `draftFile`, `signedFile` relations
- Added `DigioSigningParty` interface for signing party details
- Updated `UploadSignFileResponse` to include optional `digioResponse`

**signSlice.ts (`src/redux/features/signSlice.ts`):**

- Fixed `signUrl` type assignment to handle `undefined` values with null coalescing

**SignatureDetail.tsx (`src/pages/contract/SignatureDetail.tsx`):**

- Updated to use `draftFile` instead of `file` for original document display
- Updated to use `signedFile` instead of `signedFileUrl` for signed document
- Fixed status check from `completed` to `SIGNED` (uppercase)
- Added `handleCopyLink` function for copying signing URLs
- Added Copy icon for signer authentication URLs
- Updated document details to show `fileType` instead of `mimeType`
- Removed `attemptNumber`, added `resolutionId` and `contractId` display

**Signatures.tsx (`src/pages/contract/Signatures.tsx`):**

- Updated table to display `draftFile?.fileName` instead of `originalFileName`
- Updated file info to show `draftFile?.fileType` and `draftFile?.fileSize`

### Multi-Signer File Upload for SignaturesUpload Page

Added support for uploading files with multiple signers directly from the SignaturesUpload page.

#### Backend Changes (DueDraft Backend)

**sign.controller.ts:**

- Added `uploadFileWithSignersController` function
- Accepts file upload via multer middleware
- Parses signers array from JSON string in request body
- Uploads file to S3 and creates file record
- Sends document to Digio with multiple signers
- Creates SignRequest with associated signers
- Sends notification emails to all signers

**sign.routes.ts:**

- Added multer middleware for file uploads (50MB limit, PDF only)
- Added `POST /web/sign/upload` route with `uploadFileWithSignersController`

#### Frontend Changes (DueDraft)

**signSlice.ts (`src/redux/features/signSlice.ts`):**

- Added `uploadFileWithSigners` thunk that:
  - Creates FormData with file, name, description, and signers (JSON stringified)
  - Calls `POST /web/sign/upload` with multipart/form-data
- Added corresponding extraReducers for pending, fulfilled, rejected states

**SignaturesUpload.tsx (`src/pages/contract/SignaturesUpload.tsx`):** (In Progress)

- Changed import from `uploadSignFile` to `uploadFileWithSigners`
- Added `SignerInput` type import
- Added `Trash2`, `UserPlus` icons for multi-signer UI
- Changed state from single signer to multi-signer:
  - `signers: SignerInput[]` - list of added signers
  - `currentSigner: SignerInput` - form state for adding new signer
- Added `handleAddSigner()` function with email validation
- Added `handleRemoveSigner()` function
- Updated `handleSubmit()` to use `uploadFileWithSigners` thunk
- UI updates for multi-signer form pending completion

---

## 2025-12-24

### CA Team Member Search and Add Feature

Added the ability for CA team admins/managers to search for existing CAs without a team and add them directly, in addition to the existing invite functionality.

#### Backend Changes (DueDraft Backend)

**Repository (`src/api/web/ca-team/ca-team.repository.ts`):**

- Added `searchCaUsersWithoutTeam(search, excludeTeamId, limit)` - Searches for CA users who have no active team membership by name or email
- Added `addCaUserToTeam(teamId, caUserId, role)` - Adds an existing CA user to a team with a specified role

**Controller (`src/api/web/ca-team/ca-team.controller.ts`):**

- Added `searchCaUsersWithoutTeamController` - Handles CA search requests, requires admin/manager permissions, validates search query (min 2 chars) and teamId
- Added `addCaUserToTeamController` - Handles adding CA to team, requires admin/manager permissions

**Routes (`src/api/web/ca-team/ca-team.routes.ts`):**

- `GET /web/ca-team/ca-users/search?search=<query>&teamId=<id>&limit=<num>` - Search for CAs without a team
- `POST /web/ca-team/teams/:teamId/members/add` - Add existing CA to team (body: `{ caUserId, role }`)

#### Frontend Changes (DueDraft)

**Interfaces (`src/redux/features/interfaces/interfaces.ts`):**

- Added `SearchCaUser` interface with `id` and `user` (id, email, name) properties

**Redux Slice (`src/redux/features/caTeamSlice.ts`):**

- Added state: `caUserSearchResults: SearchCaUser[]`, `caUserSearchLoading: boolean`
- Added thunk: `searchCaUsersWithoutTeam({ search, teamId, limit? })`
- Added thunk: `addCaUserToTeam({ teamId, caUserId, role? })`
- Added action: `clearCaUserSearch()`

**WorkspaceMembers Page (`src/pages/WorkspaceMembers.tsx`):**

- Updated invite dialog with mode toggle between "Search Existing CA" and "Invite New CA"
- Search mode: Search input with results list, click to select CA, then choose role and add
- If no CAs found, option to switch to invite mode with search query pre-filled as email
- Invite mode: Works as before - sends email invitation to new CAs
- Added proper state cleanup when dialog closes

---

## Previous Sessions

### CA Team Company Onboarding Flow

- Company user selection required before questionnaire for CA users
- `/onboarding/questionnaire` shows user selection for CA, questionnaire for Company users
- Company search functionality for selecting existing company users
- Backend validation requires `companyUserId` when creating company for team
