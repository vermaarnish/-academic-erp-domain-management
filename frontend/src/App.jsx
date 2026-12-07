import { useEffect, useState } from 'react';
import { api, secureApi } from './api';
import './App.css';

const emptyForm = {
  program: '',
  batch: '',
  capacity: '',
  qualification: ''
};

function App() {

  // State variables

  const [user, setUser] = useState(null);
  const [domains, setDomains] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const [search, setSearch] = useState('');

  const [showForm, setShowForm] = useState(false);
  const [editingId, setEditingId] = useState(null);
  const [form, setForm] = useState(emptyForm);

  const [students, setStudents] = useState([]);
  const [selectedDomain, setSelectedDomain] = useState(null);

  const [busy, setBusy] = useState(false);


  // Handle Google login errors

  const [loginError, setLoginError] = useState(() => {

    const params = new URLSearchParams(window.location.search);
    const code = params.get('error');

    switch (code) {

      case 'employee_not_found':
        return 'Your Google account is not authorized. Please sign in using a registered employee account.';

      case 'unverified_email':
        return 'Your Google email address is not verified. Please verify your email and try again.';

      case 'login_failed':
        return 'Login failed. Please try again.';

      default:
        return '';
    }
  });


  // Remove authentication error parameter from URL

  useEffect(() => {

    const url = new URL(window.location.href);

    if (url.searchParams.has('error')) {

      url.searchParams.delete('error');

      window.history.replaceState(
        window.history.state,
        '',
        url.pathname + url.search + url.hash
      );
    }

  }, []);


  // 1. Load application

  useEffect(() => {

    async function loadApplication() {

      try {

        const currentUser = await api('/api/auth/me');

        setUser(currentUser);
        setLoginError('');

        const data = await api('/api/domains');

        setDomains(data);

      } catch (err) {

        if (err.status === 401) {
          setUser(null);
        } else {
          setError(err.message);
        }

      } finally {

        setLoading(false);
      }
    }

    loadApplication();

  }, []);


  // 2. Refresh domains

  async function loadDomains() {

    const data = await api('/api/domains');

    setDomains(data);
  }


  // 3. Google login

  function login() {

    setLoginError('');
    setError('');

    window.location.href =
      'http://localhost:8080/oauth2/authorization/google';
  }


  // 4. Logout

  async function logout() {

    setBusy(true);

    try {

      await secureApi('/logout', 'POST');

      setUser(null);
      setDomains([]);
      setStudents([]);
      setSelectedDomain(null);
      setShowForm(false);
      setEditingId(null);
      setForm(emptyForm);
      setSearch('');
      setError('');
      setSuccess('');
      setLoginError('');

    } catch (err) {

      setError(err.message);

    } finally {

      setBusy(false);
    }
  }


  // 5. Open Add Domain form

  function openAddForm() {

    setEditingId(null);
    setForm(emptyForm);
    setShowForm(true);

    setError('');
    setSuccess('');
  }


  // 6. Open Edit Domain form

  function openEditForm(domain) {

    setEditingId(domain.domainId);

    setForm({
      program: domain.program,
      batch: domain.batch,
      capacity: domain.capacity,
      qualification: domain.qualification
    });

    setShowForm(true);

    setError('');
    setSuccess('');
  }


  // 7. Handle form input

  function handleChange(event) {

    const { name, value } = event.target;

    setForm(previous => ({
      ...previous,
      [name]: value
    }));
  }


  // 8. Create or update domain

  async function handleSubmit(event) {

    event.preventDefault();

    setError('');
    setSuccess('');
    setBusy(true);

    const request = {
      program: form.program.trim(),
      batch: Number(form.batch),
      capacity: Number(form.capacity),
      qualification: form.qualification.trim()
    };

    try {

      if (editingId === null) {

        await secureApi(
          '/api/domains',
          'POST',
          request
        );

        setSuccess('Domain created successfully.');

      } else {

        await secureApi(
          `/api/domains/${editingId}`,
          'PUT',
          request
        );

        setSuccess('Domain updated successfully.');
      }

      setShowForm(false);
      setForm(emptyForm);
      setEditingId(null);
      setSelectedDomain(null);
      setStudents([]);

      await loadDomains();

    } catch (err) {

      setError(err.message);

    } finally {

      setBusy(false);
    }
  }


  // 9. Delete domain

  async function deleteDomain(domain) {

    const confirmed = window.confirm(
      `Are you sure you want to delete ${domain.program} (${domain.batch})?`
    );

    if (!confirmed) {
      return;
    }

    setError('');
    setSuccess('');
    setBusy(true);

    try {

      await secureApi(
        `/api/domains/${domain.domainId}`,
        'DELETE'
      );

      setSuccess('Domain deleted successfully.');

      setSelectedDomain(null);
      setStudents([]);

      await loadDomains();

    } catch (err) {

      setError(err.message);

    } finally {

      setBusy(false);
    }
  }


  // 10. View students

  async function viewStudents(domain) {

    setError('');
    setSuccess('');
    setBusy(true);
    setSelectedDomain(null);
    setStudents([]);

    try {

      const data = await api(
        `/api/domains/${domain.domainId}/students`
      );

      setStudents(data);
      setSelectedDomain(domain);

    } catch (err) {

      setError(err.message);

    } finally {

      setBusy(false);
    }
  }


  // 11. Loading screen

  if (loading) {

    return (
      <div className="loading">
        Loading Academic ERP...
      </div>
    );
  }


  // 12. Login page

  if (!user) {

    return (

      <div className="login-page">

        <div className="login-card">

          <div className="logo">ERP</div>

          <h1>Academic ERP</h1>

          <p>Student Domain Management System</p>


          {/* Authentication error message */}

          {loginError && (

            <div
              className="error"
              role="alert"
              style={{
                backgroundColor: '#fee2e2',
                color: '#b91c1c',
                border: '1px solid #fca5a5',
                borderRadius: '8px',
                padding: '12px',
                marginBottom: '20px',
                fontSize: '14px',
                lineHeight: '1.5',
                textAlign: 'center'
              }}
            >

              <strong>Authentication Failed</strong>

              <p style={{ margin: '6px 0 0' }}>
                {loginError}
              </p>

            </div>

          )}


          {/* Other application errors */}

          {!loginError && error && (

            <p className="error" role="alert">
              {error}
            </p>

          )}


          <button
            className="google-button"
            onClick={login}
          >
            Sign in with Google
          </button>

          <p className="footer-text">
            Secure access for registered employees
          </p>

        </div>

      </div>

    );
  }


  // 13. Role and dashboard statistics

  const isAdmin = user.role === 'ADMIN';

  const totalCapacity = domains.reduce(
    (sum, domain) => sum + domain.capacity, 0
  );

  const totalStudents = domains.reduce(
    (sum, domain) => sum + domain.enrolledStudents, 0
  );


  // 14. Search domains

  const filteredDomains = domains.filter(domain =>

    domain.program.toLowerCase()
      .includes(search.toLowerCase().trim())

    ||

    String(domain.batch)
      .includes(search.trim())
  );


  // 15. Main dashboard

  return (

    <div>

      <header className="navbar">

        <div>

          <h2>Academic ERP</h2>

          <small>Student Domain Management</small>

        </div>

        <div className="user-details">

          <span>{user.name || user.email}</span>

          <span className="role">{user.role}</span>

          <button
            onClick={logout}
            disabled={busy}
          >
            Logout
          </button>

        </div>

      </header>


      <main className="dashboard">

        <h1>
          {isAdmin ? 'Admin Dashboard' : 'User Dashboard'}
        </h1>

        <p>Welcome, {user.name || user.email}</p>

        {error && (

          <p className="error" role="alert">
            {error}
          </p>

        )}

        {success && (

          <p className="success">
            {success}
          </p>

        )}


        {/* Dashboard statistics */}

        <div className="stats">

          <div className="stat-card">

            <p>Total Domains</p>

            <h2>{domains.length}</h2>

          </div>


          <div className="stat-card">

            <p>Total Students</p>

            <h2>{totalStudents}</h2>

          </div>


          <div className="stat-card">

            <p>Total Capacity</p>

            <h2>{totalCapacity}</h2>

          </div>


          <div className="stat-card">

            <p>Available Seats</p>

            <h2>{totalCapacity - totalStudents}</h2>

          </div>

        </div>


        {/* Domain table */}

        <section className="table-container">

          <div className="section-header">

            <h2>Academic Domains</h2>

            {isAdmin && (

              <button
                className="primary-button"
                onClick={openAddForm}
                disabled={busy}
              >
                + Add Domain
              </button>

            )}

          </div>


          {!isAdmin && (

            <p>You have read-only access.</p>

          )}


          <input
            className="search-input"
            placeholder="Search by program or batch..."
            value={search}
            onChange={event => setSearch(event.target.value)}
          />


          <table>

            <thead>

              <tr>

                <th>ID</th>
                <th>Program</th>
                <th>Batch</th>
                <th>Capacity</th>
                <th>Enrolled</th>
                <th>Available</th>
                <th>Qualification</th>

                {isAdmin && <th>Actions</th>}

              </tr>

            </thead>


            <tbody>

              {filteredDomains.map(domain => (

                <tr key={domain.domainId}>

                  <td>{domain.domainId}</td>

                  <td>{domain.program}</td>

                  <td>{domain.batch}</td>

                  <td>{domain.capacity}</td>

                  <td>{domain.enrolledStudents}</td>

                  <td>{domain.availableSeats}</td>

                  <td>{domain.qualification}</td>


                  {isAdmin && (

                    <td>

                      <div className="action-buttons">

                        <button
                          className="view-button"
                          onClick={() => viewStudents(domain)}
                          disabled={busy}
                        >
                          Students
                        </button>


                        <button
                          className="edit-button"
                          onClick={() => openEditForm(domain)}
                          disabled={busy}
                        >
                          Edit
                        </button>


                        <button
                          className="delete-button"
                          onClick={() => deleteDomain(domain)}
                          disabled={busy}
                        >
                          Delete
                        </button>

                      </div>

                    </td>

                  )}

                </tr>

              ))}


              {filteredDomains.length === 0 && (

                <tr>

                  <td colSpan={isAdmin ? 8 : 7}>
                    No domains found.
                  </td>

                </tr>

              )}

            </tbody>

          </table>

        </section>


        {/* Add and Edit Domain modal */}

        {isAdmin && showForm && (

          <div className="modal-overlay">

            <div className="modal">

              <h2>

                {editingId === null
                  ? 'Add New Domain'
                  : 'Edit Domain'}

              </h2>


              {error && (

                <p className="error">{error}</p>

              )}


              <form onSubmit={handleSubmit}>

                <label htmlFor="program">
                  Program Name
                </label>

                <input
                  id="program"
                  name="program"
                  value={form.program}
                  onChange={handleChange}
                  maxLength={100}
                  required
                />


                <label htmlFor="batch">
                  Batch
                </label>

                <input
                  id="batch"
                  type="number"
                  name="batch"
                  value={form.batch}
                  onChange={handleChange}
                  min="2000"
                  max="2100"
                  required
                />


                <label htmlFor="capacity">
                  Capacity
                </label>

                <input
                  id="capacity"
                  type="number"
                  name="capacity"
                  value={form.capacity}
                  onChange={handleChange}
                  min="1"
                  required
                />


                <label htmlFor="qualification">
                  Qualification
                </label>

                <textarea
                  id="qualification"
                  name="qualification"
                  value={form.qualification}
                  onChange={handleChange}
                  maxLength={255}
                  required
                />


                <div className="form-actions">

                  <button
                    type="button"
                    className="cancel-button"
                    disabled={busy}
                    onClick={() => {

                      setShowForm(false);

                      setError('');
                    }}
                  >
                    Cancel
                  </button>


                  <button
                    type="submit"
                    className="primary-button"
                    disabled={busy}
                  >
                    {busy ? 'Saving...' : 'Save Domain'}
                  </button>

                </div>

              </form>

            </div>

          </div>

        )}


        {/* Enrolled students table */}

        {isAdmin && selectedDomain && (

          <section className="table-container students-section">

            <div className="section-header">

              <h2>

                Students — {selectedDomain.program}
                {' '}({selectedDomain.batch})

              </h2>


              <button
                className="cancel-button"
                onClick={() => {

                  setSelectedDomain(null);

                  setStudents([]);
                }}
              >
                Close
              </button>

            </div>


            <p>
              Total enrolled students: {students.length}
            </p>


            {students.length === 0 ? (

              <p>No students are enrolled in this domain.</p>

            ) : (

              <table>

                <thead>

                  <tr>

                    <th>Roll Number</th>
                    <th>Name</th>
                    <th>Email</th>
                    <th>CGPA</th>
                    <th>Credits</th>
                    <th>Graduation Year</th>

                  </tr>

                </thead>


                <tbody>

                  {students.map(student => (

                    <tr key={student.studentId}>

                      <td>{student.rollNumber}</td>

                      <td>
                        {student.firstName} {student.lastName}
                      </td>

                      <td>{student.email}</td>

                      <td>{student.cgpa}</td>

                      <td>{student.totalCredits}</td>

                      <td>{student.graduationYear}</td>

                    </tr>

                  ))}

                </tbody>

              </table>

            )}

          </section>

        )}

      </main>

    </div>
  );
}

export default App;