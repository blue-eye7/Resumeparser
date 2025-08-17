import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import ResumeUpload from './Components/Signup'



createRoot(document.getElementById('root')).render(
  <StrictMode>
        <ResumeUpload/>
  </StrictMode>,
)
